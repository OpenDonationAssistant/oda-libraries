package io.github.opendonationassistant.events.actions;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

public interface ActionCommand {
  @Serdeable
  public static record EnableActionCommand(
    @NotBlank String recipientId,
    @NotBlank String actionId
  ) {}

  @Serdeable
  public static record DisableActionCommand(
    @NotBlank String recipientId,
    @NotBlank String actionId
  ) {}
}
