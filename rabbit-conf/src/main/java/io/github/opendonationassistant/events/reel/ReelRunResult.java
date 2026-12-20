package io.github.opendonationassistant.events.reel;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

@Serdeable
public record ReelRunResult(
  @NotBlank String recipientId,
  @Nullable String paymentId,
  @NotBlank String widgetId,
  @NotBlank String optionId
) {}
