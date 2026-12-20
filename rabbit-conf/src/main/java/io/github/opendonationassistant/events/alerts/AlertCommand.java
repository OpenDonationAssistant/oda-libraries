package io.github.opendonationassistant.events.alerts;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

public interface AlertCommand {
  @Serdeable
  public static record CreateAlertCommand(
    @NotNull String paymentId,
    @NotBlank String recipientId,
    @NotNull String nickname,
    @NotNull String message,
    @NotNull @Valid Amount amount,
    @Nullable String url,
    @NotNull String system,
    @NotNull String event,
    @Nullable Integer count,
    @Nullable String levelName
  ) implements HasRecipientId {}

  @Serdeable
  public static record RepeatAlertCommand(
    @Nullable String alertId,
    @Nullable String originId
  ) {}
}
