package io.github.opendonationassistant.events.webhook;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Serdeable
public record WebhookChangedEvent(
  @NotBlank String id,
  @NotBlank String recipientId,
  @NotBlank String url,
  @NotNull Type type,
  @NotNull Map<String, Object> settings,
  boolean enabled,
  @NotNull Event event
) implements HasRecipientId {
  @Serdeable
  public static enum Event {
    WEBHOOK_CREATED,
    WEBHOOK_UPDATED,
    WEBHOOK_DELETED,
  }

  @Serdeable
  public static enum Type {
    DISCORD,
    TELEGRAM,
  }
}
