# ADR 0002 — shared upstream-failure handling in `oda-commons`

- **Status:** accepted
- **Date:** 2026-11-14
- **Supersedes:** decision 4 of [ADR 0001](0001-problem-json-error-responses.md)
- **Owner:** oda-libraries
- **Affects:** every service that depends on `oda-commons`

## Context

ADR 0001 fixed the status of the `Problem` built for an unhandled `RuntimeException` and
published `ApiProblem`, but it explicitly deferred the reusable upstream-failure handler
(decision 4) because of the dependency surface, the duplicate-handler risk and the migration
order.

That left the original incident only half fixed. When `kick-auth` answers `401`, the declarative
`@Client` throws `HttpClientResponseException`, but in a `CompletableFuture` command chain it
reaches the server-side exception handler wrapped in a `CompletionException`. No handler matches
the wrapped exception, so it falls through to `GlobalExceptionHandler`, which answers
`500 internal_error` with a generic message. The user is told that the server broke when what
actually happened is that their authorization code expired and they have to re-link. Meanwhile
the incident is logged at `ERROR` and pages somebody, although nothing on the server is broken.

`oda-recipient-service` carries a local workaround: an `UnexpectedExceptionHandler` that
`@Replaces` the shared `GlobalExceptionHandler` only to walk the cause chain, plus a local
`UpstreamCallExceptionHandler` and a local copy of `ApiProblem`. Every service that hits the same
upstream case will either re-implement that or report it wrong.

## Decisions

### 1. The upstream handler ships in `oda-commons`

`io.github.opendonationassistant.commons.problem.UpstreamCallExceptionHandler` is a
`@Singleton` bean implementing `ExceptionHandler<HttpClientException, HttpResponse<?>>`. It is keyed
on the transport supertype, not on `HttpClientResponseException`, so a provider that is unreachable
(connection refused, DNS, TLS, read timeout) is reported as `upstream_failure` with
`upstream no response` in the detail, exactly like a provider that answered `5xx`.
It is registered only when `oda.problems.upstream` is not `false`:

```java
@Singleton
@Requires(property = "oda.problems.upstream", value = "true", defaultValue = "true")
```

Both members are required. With `@Requires(property = "oda.problems.upstream",
defaultValue = "true")` and no `value`, Micronaut only checks that the property is *present*, so
`oda.problems.upstream=false` leaves the bean enabled; the explicit `value = "true"` is what makes
the property an opt-out, and `defaultValue = "true"` keeps the bean on when the service says
nothing.

`GlobalExceptionHandler` gained a second, `@Nullable` constructor argument of that type. It walks
the cause chain of the exception it receives (at most 16 hops, starting with the exception
itself); when it finds an `HttpClientException` and the upstream handler is present, it delegates to
it. Otherwise the existing behaviour is unchanged: `500 Internal Server Error`,
`code = internal_error`, the request id in the detail and in `parameters.id`, logged through
`AbstractExceptionHandler`.

Cause-chain unwrapping is the part that cannot live in a per-service handler: the exception type
that reaches Micronaut's handler registry is `CompletionException` (or whatever wrapper the
service's own async code used), so a handler keyed on `HttpClientResponseException` is never
selected for it.

### 2. `micronaut-http-client` is an acceptable `commons` dependency now

Decision 4 of ADR 0001 rejected the dependency because it "pulls the client stack into every
service that depends on `oda-commons`". The objections no longer hold:

1. **The stack is already there.** 21 of the 28 Micronaut service repositories in this workspace
   declare `micronaut-http-client` directly today, and `oda-rabbit-conf`/`oda-commons` consumers
   call each other over HTTP. The remaining services gain client classes on the classpath but
   create a client only when they inject a `@Client` bean or `HttpClient`; an unused client
   factory bean does not open connections or start a pool.
2. **Native image.** Services built as GraalVM native images only include reachable classes; the
   client stack that the service does not use is stripped. The services that do use a client
   already ship it.
3. **It is the only way to recognise the failure.** `HttpClientResponseException` is declared in
   `micronaut-http-client-core`. Without the dependency on the compile classpath, `commons`
   cannot reference the type, and no type-safe unwrapping of a `CompletionException`-wrapped
   client failure is possible. Parsing a message string instead would be worse in every respect.

### 3. The opt-out and what it costs

A service that wants its own mapping (or that still has a local
`HttpClientResponseException` handler and would otherwise register two beans for the same
exception type) sets:

```properties
oda.problems.upstream=false
```

With the property off:

- `UpstreamCallExceptionHandler` is not instantiated and does not log;
- `GlobalExceptionHandler` still unwraps the cause chain, finds the client failure and — because
  the upstream handler is `null` — answers `500 internal_error`, exactly as before this ADR;
- a service-side handler for `HttpClientResponseException` is the only mapping: it sees direct
  client failures, but **not** the `CompletionException`-wrapped ones, because the handler
  registry matches on the outer exception type.

In short, switching it off keeps the pre-ADR behaviour: every upstream failure, including an
expired or already-used authorization, is reported as a server error at `ERROR`. The property may
be removed once the service deletes its local handler and accepts the platform mapping.

### 4. Mapping and log levels are unchanged from ADR 0001 decision 3

- upstream `401`/`403` → **`401 Unauthorized`**, `code = upstream_unauthorized`,
  `type = /problems/upstream_unauthorized`, logged at **`WARN`**;
- every other upstream failure, including "no response", → **`500 Internal Server Error`**,
  `code = upstream_failure`, `type = /problems/upstream_failure`, logged at **`ERROR`**.

Both carry a fresh request id in the detail and in `parameters.id`, the upstream status (or
`no response`), the provider name derived from the client id (`kick-auth` → `Kick`,
`twitch-data` → `Twitch`), and `instance = request.getPath()`. The log line is emitted through
`ODALogger` with `provider`, `client`, `upstreamStatus` and `requestId` in the context map.

### 5. `ApiProblem.of(status, code, title, detail)` is the business-error builder

`ApiProblem` gained a four-argument overload that delegates with `instance == null` and
`requestId == null`. The `requestId` argument of the six-argument form is now `@Nullable` and is
reported as `parameters.id` only when it is non-null and non-blank.

The four-argument overload exists for command handlers and other business-level failures where
there is no `HttpRequest` at hand and no server-side request id to correlate (for example
"nickname is already taken"). Every hand-built `Problem.builder()` in a service must be replaced
by it: a `Problem` without a status is still answered as `400 Bad Request` by
`ThrowableProblemHandler`, which is the trap ADR 0001 decision 2 describes. `ApiProblem` always
sets the status, `type = /problems/<code>` and `parameters.code`.

### 6. A `Problem` wrapped in a `CompletableFuture` keeps its own status

`GlobalExceptionHandler` also walks the cause chain for an embedded `ThrowableProblem` **that has a
status** and hands it to `ThrowableProblemHandler` unchanged. A business error built with `ApiProblem`
and thrown from a `thenApply`/`thenCompose` lambda reaches the handler registry as a
`CompletionException`, exactly like an upstream client failure, so without this step every explicit
business status (`404`, `409`, `401 invalid_credentials`, ...) would be downgraded to
`500 internal_error`.

A status-less `Problem` found in the chain is deliberately **not** passed through: rendering it would
reintroduce the `400`/`"status":null` defect of ADR 0001, so it takes the `500 internal_error` path and
is logged. The fix for such a call site is the four-argument `ApiProblem` overload, not the handler.

The lookup order is: embedded status-carrying `Problem`, then `HttpClientResponseException`, then
`500 internal_error`.

### 7. `401` is also used for a wrong supplied credential

`ChangePassword` answers `401 invalid_credentials` when Keycloak rejects the password grant, even
though the caller is already authenticated. `401` means "the credential presented in this request was
rejected" and lets a client prompt for the password again; the response intentionally carries no
`WWW-Authenticate` header, because Basic/Bearer challenges are not in play here. Services that must
distinguish field validation from an authentication failure should use `400`/`422` instead and say so
in their own ADR note.

## Consequences

- Every service that ships a new `oda.version` recognises upstream authorization rejections
  reported by a `CompletableFuture` chain, and reports them as `401 upstream_unauthorized` at
  `WARN` instead of `500 internal_error` at `ERROR`.
- The `oda-commons` classpath grows by `micronaut-http-client` (and its transitives). Services
  without a client keep working; native images strip the unused classes.
- A service that keeps a local `HttpClientResponseException` handler must set
  `oda.problems.upstream=false` in the same release. Two handlers for one exception type do not
  stop the context from starting, but which one wins is not part of the contract, so the local
  mapping would be silently dropped (or silently kept) depending on registration order.
- `GlobalExceptionHandler`'s constructor signature changed (from one argument to two). Services
  that construct it by hand in tests must pass the upstream handler, or `null`.
- The `AbstractExceptionHandler.log` path is untouched, so `rabbit-conf`'s
  `RabbitExceptionHandler` needs no change; `rabbit-conf` is still released together with
  `commons` so consumers never resolve a mixed pair.

## Rollout

Status on 2026-11-14: steps 2-4 are implemented in the working trees (all 27 consumer
repositories pinned to `0.12.251`, the recipient-service package deleted). Step 1 is still open — the
artifact has to be published, and `0.12.251` must be replaced by the build number of that workflow
run. Step 5 remains a client-side audit.

1. Release `oda-libraries` (`commons` and `rabbit-conf` together) and read the exact
   `0.12.<build number>` version from the workflow run.
2. Bump `${oda.version}` in the consumers that route upstream calls through a
   `CompletableFuture` first: `oda-recipient-service`, `oda-actions-service`,
   `oda-automation-service`, `oda-config-service`, `oda-history-service`, `oda-lolka-service`,
   `oda-mcp-service`, `oda-news-service`, `oda-subscriptions-service`, `oda-telegram-service`,
   `oda-widgets-service`, `oda-payment-processing`, `oda-discord-service`,
   `oda-donationgoal-service`, `oda-twitch-service`, `oda-vk-service`, `oda-kick-service`,
   `oda-paywall-service`, `oda-tribute-service`, `oda-indexes-service`,
   `oda-streamelements-service`, `oda-voting-service`.
3. In each consumer, delete the local `HttpClientResponseException` handler (the shared bean is
   default-on, so the local one is a duplicate) and replace hand-built `Problem.builder()` calls
   with `ApiProblem`. Set `oda.problems.upstream=false` only for the release window in which the
   local handler is still present.
4. Only after every consumer is bumped, delete the `io.github.opendonationassistant.problem`
   package of `oda-recipient-service` (its `ApiProblem`, `UpstreamCallExceptionHandler` and
   `UnexpectedExceptionHandler`, which exists solely to work around the missing shared handler)
   and drop its `@Replaces(GlobalExceptionHandler.class)` override.
5. Audit client code that reacts to `500` on OAuth linking flows and switch it to the
   `upstream_unauthorized` code, so the re-link prompt survives the migration.

## Links

- [ADR 0001 — RFC 7807 error responses for unhandled and upstream failures](0001-problem-json-error-responses.md)
- `commons/src/main/java/io/github/opendonationassistant/commons/problem/UpstreamCallExceptionHandler.java`
- `commons/src/main/java/io/github/opendonationassistant/commons/GlobalExceptionHandler.java`
- `commons/src/main/java/io/github/opendonationassistant/commons/problem/ApiProblem.java`
