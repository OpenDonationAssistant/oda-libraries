package io.github.opendonationassistant.events.kick;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.jspecify.annotations.Nullable;

public interface KickCommand {
  @Serdeable
  public static record LinkKickAccount(
    @NotBlank String kickId,
    @NotBlank String username,
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId
  ) {}

  @Serdeable
  public static record UnlinkKickAccount(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId
  ) {}

  @Serdeable
  public static record SendKickMessageCommand(
    @NotBlank String recipientId,
    @NotBlank String senderRefreshTokenId,
    @NotBlank String recipientKickId,
    @NotBlank String message
  ) {}

  @Serdeable
  public static record SubscribeAllKickEventsCommand(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId
  ) {}

  @Serdeable
  public static record SubscribeKickEventsCommand(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId,
    @NotNull List<@NotBlank String> events
  ) {}

  @Serdeable
  public static record UnsubscribeKickEventsCommand(
    @NotBlank String recipientId,
    @NotBlank String refreshTokenId,
    @Nullable List<String> events
  ) {}
}
