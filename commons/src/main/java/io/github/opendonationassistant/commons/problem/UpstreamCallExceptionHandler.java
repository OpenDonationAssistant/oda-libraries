package io.github.opendonationassistant.commons.problem;

import io.github.opendonationassistant.commons.logging.ODALogger;
import io.micronaut.context.annotation.Requires;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.exceptions.HttpClientException;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import io.micronaut.problem.ThrowableProblemHandler;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.zalando.problem.Status;

@Singleton
@Requires(property = "oda.problems.upstream", value = "true", defaultValue = "true")
public class UpstreamCallExceptionHandler
  implements ExceptionHandler<HttpClientException, HttpResponse<?>> {

  static final String CODE_UNAUTHORIZED = "upstream_unauthorized";
  static final String CODE_FAILURE = "upstream_failure";

  private final ODALogger log = new ODALogger(this);
  private final ThrowableProblemHandler delegate;

  @Inject
  public UpstreamCallExceptionHandler(ThrowableProblemHandler delegate) {
    this.delegate = delegate;
  }

  @Override
  public HttpResponse<?> handle(
    @SuppressWarnings("rawtypes") HttpRequest request,
    HttpClientException exception
  ) {
    var id = UUID.randomUUID().toString();
    var client = Optional.ofNullable(exception.getServiceId()).orElse("unknown");
    var provider = providerName(exception.getServiceId());
    var upstream = status(exception);
    var rejected = upstream
      .map(UpstreamCallExceptionHandler::isAuthorizationRejection)
      .orElse(false);

    var context = Map.<String, Object>of(
      "provider",
      provider,
      "client",
      client,
      "upstreamStatus",
      upstream.map(HttpStatus::getCode).orElse(-1),
      "requestId",
      id
    );
    if (rejected) {
      log.warn("Upstream rejected the authorization", context);
    } else {
      log.error("Upstream request failed", context, exception);
    }

    var status = rejected ? Status.UNAUTHORIZED : Status.INTERNAL_SERVER_ERROR;
    var code = rejected ? CODE_UNAUTHORIZED : CODE_FAILURE;
    var title = rejected
      ? "%s authorization failed".formatted(provider)
      : "%s request failed".formatted(provider);
    var detail = rejected
      ? (
        "%s rejected the authorization (client %s, upstream %s). The authorization code may be "
          + "expired or already used, restart the linking flow and try again. Request id: %s"
      ).formatted(provider, client, upstreamStatus(upstream), id)
      : (
        "%s did not complete the request (client %s, upstream %s). Try again later and report the "
          + "request id if the problem persists: %s"
      ).formatted(provider, client, upstreamStatus(upstream), id);

    return delegate.handle(
      request,
      ApiProblem.of(status, code, title, detail, request.getPath(), id)
    );
  }

  private static Optional<HttpStatus> status(HttpClientException exception) {
    if (exception instanceof HttpClientResponseException response) {
      return Optional.of(response.getStatus());
    }
    return Optional.empty();
  }

  private static boolean isAuthorizationRejection(HttpStatus status) {
    return status.getCode() == 401 || status.getCode() == 403;
  }

  private static String upstreamStatus(Optional<HttpStatus> status) {
    return status
      .map(it -> "%d %s".formatted(it.getCode(), it.getReason()))
      .orElse("no response");
  }

  static String providerName(@Nullable String serviceId) {
    if (serviceId == null || serviceId.isBlank()) {
      return "Upstream service";
    }
    var name = serviceId;
    for (var suffix : new String[] { "-auth", "-data", "-api" }) {
      if (name.endsWith(suffix) && name.length() > suffix.length()) {
        name = name.substring(0, name.length() - suffix.length());
        break;
      }
    }
    return Character.toUpperCase(name.charAt(0)) + name.substring(1);
  }
}
