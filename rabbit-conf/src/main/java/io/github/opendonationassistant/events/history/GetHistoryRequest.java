package io.github.opendonationassistant.events.history;

import io.micronaut.data.model.Pageable;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;

@Serdeable
public record GetHistoryRequest(
  @NotBlank String recipientId,
  @NotNull Pageable pageable,
  @Nullable List<String> systems,
  @Nullable List<String> events,
  @Nullable Instant after,
  @Nullable Instant before
) {}
