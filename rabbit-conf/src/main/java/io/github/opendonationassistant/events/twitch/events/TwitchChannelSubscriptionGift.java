package io.github.opendonationassistant.events.twitch.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record TwitchChannelSubscriptionGift(
  @NotBlank String id,
  @NotBlank String recipientId,
  @NotNull String username,
  @NotNull String tier,
  @NotNull Number amount,
  @NotNull Number total
) implements HasRecipientId {}
