package io.github.opendonationassistant.events.kick.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record KickStreamMetadataUpdatedEvent(
  @NotNull String id,
  @NotNull String recipientId,
  @NotNull String title,
  @NotNull String category,
  @NotNull String language
) implements HasRecipientId {}
