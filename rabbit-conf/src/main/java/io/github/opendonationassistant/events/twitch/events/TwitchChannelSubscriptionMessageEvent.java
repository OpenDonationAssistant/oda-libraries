package io.github.opendonationassistant.events.twitch.events;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Serdeable
public record TwitchChannelSubscriptionMessageEvent(
  @NotBlank String id,
  @NotBlank String recipientId,
  @NotNull String username,
  @NotNull String tier,
  @NotNull @Valid Message message,
  @NotNull Integer cumulativeMonths,
  @NotNull Integer totalMonths,
  @NotNull Integer streakMonths
)
  implements HasRecipientId {
  @Serdeable
  public static record Message(
    @NotNull String text,
    @NotNull List<@Valid Emote> emotes
  ) {}

  @Serdeable
  public static record Emote(
    @NotNull Integer begin,
    @NotNull Integer end,
    @NotNull String id
  ) {}
}
