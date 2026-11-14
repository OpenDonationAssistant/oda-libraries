package io.github.opendonationassistant.commons;

import io.github.opendonationassistant.commons.problem.ApiProblem;
import io.github.opendonationassistant.commons.problem.UpstreamCallExceptionHandler;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.client.exceptions.HttpClientException;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import io.micronaut.problem.ThrowableProblemHandler;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.UUID;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;
import org.zalando.problem.Status;
import org.zalando.problem.ThrowableProblem;

@Singleton
public class GlobalExceptionHandler
  extends AbstractExceptionHandler
  implements ExceptionHandler<RuntimeException, HttpResponse<?>> {

  private static final int MAX_CAUSE_HOPS = 16;

  private final ThrowableProblemHandler delegate;
  private final @Nullable UpstreamCallExceptionHandler upstreamCallHandler;

  @Inject
  public GlobalExceptionHandler(
    ThrowableProblemHandler delegate,
    @Nullable UpstreamCallExceptionHandler upstreamCallHandler
  ) {
    super();
    this.delegate = delegate;
    this.upstreamCallHandler = upstreamCallHandler;
  }

  @Override
  public HttpResponse<?> handle(
    @SuppressWarnings("rawtypes") HttpRequest request,
    RuntimeException exception
  ) {
    var problem = embeddedProblem(exception);
    if (problem != null) {
      return delegate.handle(request, problem);
    }

    var upstreamFailure = upstreamFailure(exception);
    if (upstreamFailure != null && upstreamCallHandler != null) {
      return upstreamCallHandler.handle(request, upstreamFailure);
    }

    var id = UUID.randomUUID().toString();
    log(exception, id);

    return delegate.handle(
      request,
      ApiProblem.of(
        Status.INTERNAL_SERVER_ERROR,
        "internal_error",
        "Internal Server Error",
        "The request could not be completed. Report the request id: " + id,
        request.getPath(),
        id
      )
    );
  }

  private static @Nullable ThrowableProblem embeddedProblem(
    RuntimeException exception
  ) {
    return findInCauseChain(
      exception,
      ThrowableProblem.class,
      problem -> problem.getStatus() != null
    );
  }

  private static @Nullable HttpClientException upstreamFailure(
    RuntimeException exception
  ) {
    return findInCauseChain(exception, HttpClientException.class, failure -> true);
  }

  private static <T> @Nullable T findInCauseChain(
    Throwable throwable,
    Class<T> type,
    Predicate<T> accept
  ) {
    Throwable current = throwable;
    var hops = 0;
    while (current != null && hops < MAX_CAUSE_HOPS) {
      if (type.isInstance(current)) {
        var candidate = type.cast(current);
        if (accept.test(candidate)) {
          return candidate;
        }
      }
      current = current.getCause();
      hops++;
    }
    return null;
  }
}
