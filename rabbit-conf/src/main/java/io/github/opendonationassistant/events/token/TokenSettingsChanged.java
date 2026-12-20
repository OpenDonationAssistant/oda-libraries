package io.github.opendonationassistant.events.token;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.jspecify.annotations.Nullable;

@Serdeable
public record TokenSettingsChanged(
  @NotBlank String id,
  @NotBlank String type,
  @NotBlank String recipientId,
  @NotNull String system,
  boolean enabled,
  boolean deleted,
  @Nullable Map<String, Object> settings,
  @NotNull Event event
) implements HasRecipientId {
  @Serdeable
  public static enum Event {
    TOKEN_CREATED,
    TOKEN_UPDATED,
    SETTINGS_CHANGED,
    TOKEN_TOGGLED,
    TOKEN_DELETED,
  }
}
