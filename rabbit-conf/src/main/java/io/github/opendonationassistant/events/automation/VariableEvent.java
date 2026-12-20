package io.github.opendonationassistant.events.automation;

import io.github.opendonationassistant.events.HasRecipientId;
import jakarta.validation.constraints.NotNull;

public sealed interface VariableEvent extends HasRecipientId permits VariableCreated, VariableUpdated {
  @NotNull
  String id();

  @NotNull
  String name();

  @NotNull
  String type();

  @NotNull
  String value();
}
