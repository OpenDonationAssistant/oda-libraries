package io.github.opendonationassistant.events.history.event;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

@Serdeable
public record ReelResultHistoryEvent(
    // TODO rename event and send to Exchange.REEL
  @Nullable String source,
  @Nullable String originId,
  @NotBlank String recipientId,
  @NotBlank String widgetId,
  @NotBlank String optionId,
  @NotNull String title
) implements HasRecipientId {}
