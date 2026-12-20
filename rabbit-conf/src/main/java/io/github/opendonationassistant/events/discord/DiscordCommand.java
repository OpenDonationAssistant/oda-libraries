package io.github.opendonationassistant.events.discord;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

public interface DiscordCommand {
  @Serdeable
  public static record SendDiscordMessageCommand(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId,
    @NotBlank String channelId,
    @NotBlank String content,
    @Nullable Boolean tts
  ) {}

  @Serdeable
  public static record SendDiscordWebhookMessageCommand(
    @NotBlank String recipientId,
    @NotBlank String message
  ) {}
}
