package io.github.opendonationassistant.events.donaton;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public interface DonatonCommand {
  @Serdeable
  public static record ChangeDonatonCommand(
    @NotBlank String recipientId,
    @NotNull @Valid Amount change,
    @NotBlank String paymentId
  ) implements HasRecipientId {}
}
