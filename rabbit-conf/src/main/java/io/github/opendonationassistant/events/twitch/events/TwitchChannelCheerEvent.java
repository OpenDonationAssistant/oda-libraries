package io.github.opendonationassistant.events.twitch.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record TwitchChannelCheerEvent(
  @NotBlank String id,
  @NotBlank String recipientId,
  @Nullable String username,
  @NotNull String message,
  @NotNull String bits
) implements HasRecipientId {}
