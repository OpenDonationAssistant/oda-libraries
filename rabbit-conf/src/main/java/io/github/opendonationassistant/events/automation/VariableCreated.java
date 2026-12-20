package io.github.opendonationassistant.events.automation;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record VariableCreated(
  @NotNull String id,
  @NotNull String recipientId,
  @NotNull String name,
  @NotNull String type,
  @NotNull String value
) implements VariableEvent {}
