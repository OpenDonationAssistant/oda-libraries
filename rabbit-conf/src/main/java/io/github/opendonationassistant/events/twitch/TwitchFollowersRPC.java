package io.github.opendonationassistant.events.twitch;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

public interface TwitchFollowersRPC {
  @Serdeable
  public static record FollowersCountRequest(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId,
    @NotBlank String broadcasterId
  ) {}

  @Serdeable
  public static record FollowersCountResponse(
    @Nullable Integer followers,
    @NotNull String message
  ) {}
}
