package io.github.opendonationassistant.events.vk;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

public interface VKCommand {
  @Serdeable
  public static record LinkVkAccount(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId,
    @NotBlank String id,
    @NotBlank String username,
    @NotBlank String channelUrl
  ) {}

  @Serdeable
  public static record UnlinkVkAccount(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId
  ) {}

  @Serdeable
  public static record SendVKLiveMessageCommand(
    @NotBlank String recipientId,
    @NotBlank String senderRefreshTokenId,
    @NotBlank String recipientVkId,
    @NotBlank String message
  ) {}
}
