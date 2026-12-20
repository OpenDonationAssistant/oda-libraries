package io.github.opendonationassistant.events.goal;

import io.github.opendonationassistant.commons.Amount;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record GoalWidgetCommand(
  @NotNull String type,
  @NotNull String goalId,
  @NotNull String fullDescription,
  @NotNull String briefDescription,
  @NotNull @Valid Amount requiredAmount,
  @NotNull @Valid Amount accumulatedAmount
) {}
