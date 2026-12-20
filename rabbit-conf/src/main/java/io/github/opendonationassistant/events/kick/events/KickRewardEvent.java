package io.github.opendonationassistant.events.kick.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Serdeable
public record KickRewardEvent(
  @NotNull String id,
  @NotNull String recipientId,
  @NotNull String username,
  @NotNull String rewardTitle,
  @NotNull String rewardId,
  @NotNull String input,
  @NotNull String status,
  @NotNull Integer cost,
  @NotNull String redeemerId,
  @NotNull Instant timestamp
) implements HasRecipientId {}
