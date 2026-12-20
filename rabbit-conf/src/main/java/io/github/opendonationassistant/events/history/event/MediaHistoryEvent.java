package io.github.opendonationassistant.events.history.event;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

@Serdeable
public record MediaHistoryEvent (
  @Nullable String source,
  @Nullable String originId,
  @NotBlank String recipientId,
  @NotBlank String mediaId,
  @NotBlank String url,
  @NotNull String title,
  @NotNull String thumbnail
) implements HasRecipientId {}
