package io.github.opendonationassistant.events.media;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

@Serdeable
public record ReadyVideoNotification(
  @NotNull String id,
  @NotNull String originId,
  @NotNull String provider,
  @NotNull String url,
  @NotNull String title,
  @NotNull String thumbnail,
  @NotNull String status,
  @Nullable String owner,
  @Nullable String recipientId,
  @Nullable Instant readyTimestamp,
  @Nullable String paymentId,
  @NotNull String system
) {}
