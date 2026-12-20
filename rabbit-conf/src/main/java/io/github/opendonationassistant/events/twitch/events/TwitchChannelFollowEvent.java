package io.github.opendonationassistant.events.twitch.events;

import java.time.Instant;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record TwitchChannelFollowEvent(
  @NotBlank String id,
  @NotBlank String recipientId,
  @NotNull String username,
  @NotNull Instant timestamp
) implements HasRecipientId {}
