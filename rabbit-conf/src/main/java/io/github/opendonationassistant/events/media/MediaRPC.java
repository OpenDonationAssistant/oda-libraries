package io.github.opendonationassistant.events.media;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

public interface MediaRPC {
  @Serdeable
  public static record AddMediaRequest(
    @NotNull String id,
    @NotNull String url,
    @NotBlank String requester,
    @NotBlank String recipientId,
    @NotBlank String system
  ) {}

  @Serdeable
  public static record AddMediaResponse(
    @Nullable String id,
    @NotNull String message
  ) {}
}
