package io.github.opendonationassistant.events.recipient;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

public interface RecipientCommand {
  @Serdeable
  public static record EnableFeatureCommand(
    @NotBlank String recipientId,
    @NotBlank String name
  ) {}
}
