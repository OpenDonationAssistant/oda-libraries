package io.github.opendonationassistant.events.streamelements;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

@Serdeable
public record StreamElementsEvent(@NotNull @Valid Detail detail) {
  @Serdeable
  public record Detail(@NotNull String listener, @NotNull Payload event) {}

  @Serdeable
  public record Payload(
    @Nullable String name,
    @Nullable Long amount,
    @Nullable String message,
    @Nullable Boolean gifted,
    @Nullable String sender,
    @Nullable Boolean bulkGifted,
    @Nullable Boolean isCommunityGift,
    @Nullable Boolean playedAsCommunityGift
  ) {
    public static Payload empty() {
      return new Payload(null, null, null, null, null, null, null, null);
    }

    public Payload withName(String name) {
      return new Payload(
        name,
        amount,
        message,
        gifted,
        sender,
        bulkGifted,
        isCommunityGift,
        playedAsCommunityGift
      );
    }

    public Payload withAmount(Long amount) {
      return new Payload(
        name,
        amount,
        message,
        gifted,
        sender,
        bulkGifted,
        isCommunityGift,
        playedAsCommunityGift
      );
    }

    public Payload withMessage(String message) {
      return new Payload(
        name,
        amount,
        message,
        gifted,
        sender,
        bulkGifted,
        isCommunityGift,
        playedAsCommunityGift
      );
    }
  }
}
