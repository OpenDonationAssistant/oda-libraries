package io.github.opendonationassistant.rabbit;

import io.micronaut.rabbitmq.annotation.Binding;
import io.micronaut.rabbitmq.annotation.RabbitClient;
import io.micronaut.rabbitmq.annotation.RabbitProperty;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

@RabbitClient("rpc")
@RabbitProperty(name = "replyTo", value = "amq.rabbitmq.reply-to")
public interface TokenRPC {
  @Binding("token")
  TokenResponse token(TokenRequest request);

  @Serdeable
  public static record TokenRequest(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId
  ) {}

  @Serdeable
  public static record TokenResponse(@Nullable String token, String message) {}
}
