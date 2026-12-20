package io.github.opendonationassistant.events.kick.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Serdeable
public record KickChannelSubscribeEvent(
  @NotBlank String id,
  @NotBlank String recipientId,
  @NotNull String username,
  @NotNull Integer duration,
  @NotNull Instant createdAt
) implements HasRecipientId {}
