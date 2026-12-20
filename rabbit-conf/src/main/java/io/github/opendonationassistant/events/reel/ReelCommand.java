package io.github.opendonationassistant.events.reel;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

public class ReelCommand {

  @Serdeable
  public static record TriggerReelCommand(
    @NotNull String widgetId,
    @NotNull String recipientId,
    @NotNull String source,
    @Nullable String originId
  ) {}

  @Serdeable
  public static record LinkReelCommand(
    @NotBlank String recipientId,
    @NotBlank String paymentId,
    @NotNull @Valid Amount amount
  ) implements HasRecipientId {}
}
