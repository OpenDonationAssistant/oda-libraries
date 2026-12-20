package io.github.opendonationassistant.events.twitch;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

public interface TwitchCommand {
  @Serdeable
  public static record SubscribeEvent(
    @NotBlank String twitchId,
    @NotBlank String event
  ) {}

  @Serdeable
  public static record UnsubscribeEvent(
    @NotBlank String twitchId,
    @NotBlank String event
  ) {}

  @Serdeable
  public static record UnsubscribeAllEvent(@NotBlank String twitchId) {}

  @Serdeable
  public static record LinkAccount(
    @NotBlank String recipientId,
    @NotBlank String twitchId,
    @NotBlank String twitchLogin,
    @NotBlank String refreshTokenId
  ) {}

  @Serdeable
  public static record SendTwitchMessageCommand(
    @NotBlank String recipientId,
    @NotBlank String senderRefreshTokenId,
    @NotBlank String recipientTwitchId,
    @NotBlank String message
  ) {}

  @Serdeable
  public static record SendAndPinChatMessageCommand(
    @NotBlank String recipientId,
    @NotBlank String senderRefreshTokenId,
    @NotBlank String recipientTwitchId,
    @NotBlank String message
  ) {}

  @Serdeable
  public static record TwitchAnnounceCommand(
    @NotBlank String recipientId,
    @NotBlank String senderRefreshTokenId,
    @NotBlank String recipientTwitchId,
    @NotBlank String moderatorTwitchId,
    @NotBlank String message,
    @Nullable String color
  ) {}

  @Serdeable
  public static record TwitchShoutoutCommand(
    @NotBlank String recipientId,
    @NotBlank String targetTwitchId
  ) {}

  @Serdeable
  public static record LinkTwitchAccount(
    @NotBlank String recipientId,
    @NotBlank String twitchId,
    @NotBlank String twitchLogin,
    @NotBlank String refreshTokenId
  ) {}

  @Serdeable
  public static record SubscribeAllTwitchEventsCommand(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId
  ) {}

  @Serdeable
  public static record SubcribeTwitchEventsCommand(
    @NotBlank String token,
    @NotBlank String recipientId,
    @NotBlank String twitchId,
    @NotBlank String refreshTokenId,
    @NotBlank String event
  ) {}

  @Serdeable
  public static record UnsubscribeAllTwitchEventsCommand(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId
  ) {}
}
