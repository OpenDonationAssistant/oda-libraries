package io.github.opendonationassistant.events.history.event;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

@Serdeable
public record GoalHistoryEvent(
  @Nullable String source,
  @Nullable String originId,
  @NotBlank String recipientId,
  @NotNull String widgetId,
  @NotNull String goalId,
  @NotNull String title,
  @NotNull @Valid Amount amount,
  @Valid @Nullable Amount requiredAmount
)
  implements HasRecipientId {}
