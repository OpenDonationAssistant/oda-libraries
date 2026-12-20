package io.github.opendonationassistant.events.goal;

import io.github.opendonationassistant.commons.Amount;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record UpdatedGoal(
  @NotNull String goalId,
  @NotNull String widgetId,
  @NotBlank String recipientId,
  @NotNull String fullDescription,
  @NotNull String briefDescription,
  @NotNull @Valid Amount requiredAmount,
  @NotNull @Valid Amount accumulatedAmount,
  @NotNull Boolean isDefault
) {}
