package io.github.opendonationassistant.commons.problem;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.exceptions.HttpClientException;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.problem.ThrowableProblemHandler;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.mockito.ArgumentCaptor;
import org.zalando.problem.ThrowableProblem;

class UpstreamCallExceptionHandlerTest {

  private static final String PATH = "/recipients/commands/link-kick";

  private final ThrowableProblemHandler delegate = mock(
    ThrowableProblemHandler.class
  );

  @Test
  void rejectedAuthorizationBecomesUnauthorizedProblem() {
    var problem = handle(upstreamFailure("kick-auth", HttpStatus.UNAUTHORIZED));

    assertEquals(401, requireNonNull(problem.getStatus()).getStatusCode());
    assertEquals("Kick authorization failed", problem.getTitle());
    assertEquals(
      URI.create("/problems/upstream_unauthorized"),
      problem.getType()
    );
    assertEquals("upstream_unauthorized", problem.getParameters().get("code"));
    assertEquals(URI.create(PATH), requireNonNull(problem.getInstance()));
    var detail = requireNonNull(problem.getDetail());
    assertTrue(detail.contains("kick-auth"), detail);
    assertTrue(detail.contains("expired"), detail);
    assertTrue(detail.contains("restart the linking flow"), detail);
    var id = requireNonNull(problem.getParameters().get("id"));
    assertFalse(id.toString().isBlank());
  }

  @Test
  void rejectedForbiddenBecomesUnauthorizedProblem() {
    var problem = handle(upstreamFailure("kick-auth", HttpStatus.FORBIDDEN));

    assertEquals(401, requireNonNull(problem.getStatus()).getStatusCode());
    assertEquals("upstream_unauthorized", problem.getParameters().get("code"));
    assertEquals("Kick authorization failed", problem.getTitle());
  }

  @Test
  void otherUpstreamFailureBecomesInternalServerError() {
    var problem = handle(
      upstreamFailure("kick-auth", HttpStatus.INTERNAL_SERVER_ERROR)
    );

    assertEquals(500, requireNonNull(problem.getStatus()).getStatusCode());
    assertEquals("Kick request failed", problem.getTitle());
    assertEquals(URI.create("/problems/upstream_failure"), problem.getType());
    assertEquals("upstream_failure", problem.getParameters().get("code"));
    assertTrue(requireNonNull(problem.getDetail()).contains("500"));
    assertEquals(URI.create(PATH), requireNonNull(problem.getInstance()));
    assertFalse(
      requireNonNull(problem.getParameters().get("id")).toString().isBlank()
    );
  }

  @Test
  void providerNameIsDerivedFromClientId() {
    var problem = handle(
      upstreamFailure("twitch-data", HttpStatus.INTERNAL_SERVER_ERROR)
    );

    assertEquals("Twitch request failed", problem.getTitle());
  }

  @Test
  void unknownClientUsesGenericProviderName() {
    var exception = new HttpClientResponseException(
      "boom",
      HttpResponse.status(HttpStatus.BAD_REQUEST)
    );

    var problem = handle(exception);

    assertEquals(500, requireNonNull(problem.getStatus()).getStatusCode());
    assertEquals("Upstream service request failed", problem.getTitle());
    assertTrue(requireNonNull(problem.getDetail()).contains("unknown"));
  }

  @Test
  void blankClientIdUsesGenericProviderName() {
    var exception = new HttpClientResponseException(
      "boom",
      HttpResponse.status(HttpStatus.BAD_REQUEST)
    );
    exception.setServiceId("   ");

    var problem = handle(exception);

    assertEquals("Upstream service request failed", problem.getTitle());
  }


  @Test
  public void testAuthorizationRejectionIsWarnAndOtherFailuresAreError() {
    var logger = (Logger) LoggerFactory.getLogger(
      UpstreamCallExceptionHandler.class
    );
    var appender = new ListAppender<ILoggingEvent>();
    appender.start();
    logger.addAppender(appender);

    try {
      var handler = new UpstreamCallExceptionHandler(delegate);
      handler.handle(
        HttpRequest.GET("/recipients/commands/link-kick"),
        upstreamFailure("kick-auth", HttpStatus.UNAUTHORIZED)
      );
      assertEquals(Level.WARN, appender.list.getLast().getLevel());

      handler.handle(
        HttpRequest.GET("/recipients/commands/link-kick"),
        upstreamFailure("kick-auth", HttpStatus.INTERNAL_SERVER_ERROR)
      );
      assertEquals(Level.ERROR, appender.list.getLast().getLevel());

      var transport = new HttpClientException("Connection refused");
      transport.setServiceId("kick-auth");
      handler.handle(
        HttpRequest.GET("/recipients/commands/link-kick"),
        transport
      );
      assertEquals(Level.ERROR, appender.list.getLast().getLevel());
      var warnings = appender.list
        .stream()
        .filter(event -> event.getLevel() == Level.WARN)
        .toList();
      var errors = appender.list
        .stream()
        .filter(event -> event.getLevel() == Level.ERROR)
        .toList();
      assertEquals(1, warnings.size());
      assertNull(warnings.getFirst().getThrowableProxy());
      assertEquals(2, errors.size());
      assertTrue(
        errors.stream().allMatch(event -> event.getThrowableProxy() != null),
        "every upstream failure must log its throwable"
      );
    } finally {
      logger.detachAppender(appender);
    }
  }

  @Test
  public void testTransportFailureWithoutAResponseBecomesUpstreamFailure() {
    var exception = new HttpClientException("Connection refused");
    exception.setServiceId("kick-auth");

    var problem = handle(exception);

    assertEquals(500, requireNonNull(problem.getStatus()).getStatusCode());
    assertEquals("upstream_failure", problem.getParameters().get("code"));
    assertEquals("Kick request failed", problem.getTitle());
    assertTrue(requireNonNull(problem.getDetail()).contains("no response"));
  }

  private ThrowableProblem handle(HttpClientException exception) {
    when(delegate.handle(any(), any())).thenReturn(
      HttpResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
    );
    var handler = new UpstreamCallExceptionHandler(delegate);
    handler.handle(HttpRequest.GET(PATH), exception);
    var captor = ArgumentCaptor.forClass(ThrowableProblem.class);
    verify(delegate).handle(any(), captor.capture());
    return captor.getValue();
  }

  private static HttpClientResponseException upstreamFailure(
    String client,
    HttpStatus status
  ) {
    var exception = new HttpClientResponseException(
      "Client '%s': %s".formatted(client, status.getReason()),
      HttpResponse.status(status)
    );
    exception.setServiceId(client);
    return exception;
  }
}
