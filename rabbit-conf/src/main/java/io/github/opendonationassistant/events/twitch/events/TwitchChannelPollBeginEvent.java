package io.github.opendonationassistant.events.twitch.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

@Serdeable
public record TwitchChannelPollBeginEvent(
  @NotBlank String id,
  @NotBlank String recipientId
) implements HasRecipientId {}
