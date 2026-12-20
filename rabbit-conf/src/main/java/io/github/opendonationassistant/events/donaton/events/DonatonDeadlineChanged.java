package io.github.opendonationassistant.events.donaton.events;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

@Serdeable
public record DonatonDeadlineChanged(
  @Nullable String source,
  @Nullable String originId,
  @NotBlank String donationId,
  @NotNull Instant before,
  @NotNull Instant after
) {}
