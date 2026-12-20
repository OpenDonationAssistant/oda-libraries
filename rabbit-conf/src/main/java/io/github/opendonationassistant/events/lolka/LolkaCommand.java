package io.github.opendonationassistant.events.lolka;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;

public interface LolkaCommand {
  @Serdeable
  public static record SendLolkaMessageCommand(
    @NotBlank String channelId,
    @NotBlank String content
  ) {}
}
