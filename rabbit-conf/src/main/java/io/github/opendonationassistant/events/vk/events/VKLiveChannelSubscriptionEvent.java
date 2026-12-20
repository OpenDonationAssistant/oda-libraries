package io.github.opendonationassistant.events.vk.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Serdeable
public record VKLiveChannelSubscriptionEvent(
  @NotBlank String id,
  @NotBlank String recipientId,
  @NotNull String username,
  @NotBlank String tier,
  @NotNull Long amount,
  @NotNull Instant renewedAt
) implements HasRecipientId {}
