package io.github.opendonationassistant.events.telegram;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

public interface TelegramCommand {
  @Serdeable
  public static record SendTelegramMessageCommand(
    @NotBlank String chatId,
    @NotBlank String text
  ) {}
}
