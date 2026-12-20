package io.github.opendonationassistant.events.news;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record AddedWarningEvent(
  @NotNull String recipientId,
  @NotNull String message
) implements HasRecipientId {}
