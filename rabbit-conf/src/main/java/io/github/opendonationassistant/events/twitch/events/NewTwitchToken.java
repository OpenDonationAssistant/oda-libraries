package io.github.opendonationassistant.events.twitch.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record NewTwitchToken(
  @NotBlank String recipientId,
  @NotBlank String twitchId,
  @NotNull String twitchLogin,
  @NotBlank String refreshTokenId
) implements HasRecipientId {}
