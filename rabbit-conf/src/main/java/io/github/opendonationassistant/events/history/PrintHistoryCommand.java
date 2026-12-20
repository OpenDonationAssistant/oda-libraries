package io.github.opendonationassistant.events.history;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;

@Serdeable
public record PrintHistoryCommand(
  @NotBlank String recipientId,
  @NotBlank String printId,
  @Nullable List<String> systems,
  @Nullable List<String> events,
  @Nullable Instant after,
  @Nullable Instant before
) {}
