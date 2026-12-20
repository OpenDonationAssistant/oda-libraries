package io.github.opendonationassistant.events.automation;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record VariableDeleted(
  @NotNull String id,
  @NotNull String recipientId,
  @NotNull String name,
  @NotNull String type,
  @NotNull String value
) implements HasRecipientId {}
