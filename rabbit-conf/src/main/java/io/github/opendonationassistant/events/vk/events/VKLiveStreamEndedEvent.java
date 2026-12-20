package io.github.opendonationassistant.events.vk.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Serdeable
public record VKLiveStreamEndedEvent(
  @NotNull String id,
  @NotNull String recipientId,
  @NotNull String videoId,
  @NotNull String previewUrl,
  @NotNull String title,
  @NotNull Instant startedAt,
  @NotNull Instant endedAt
) implements HasRecipientId {}
