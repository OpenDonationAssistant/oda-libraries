package io.github.opendonationassistant.events.kick.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Serdeable
public record KickStreamStartedEvent(
  @NotNull String id,
  @NotNull String recipientId,
  @NotNull String title,
  @NotNull String thumbnailUrl,
  @NotNull Instant startedAt
) implements HasRecipientId {}
