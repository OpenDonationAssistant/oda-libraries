package io.github.opendonationassistant.events.recipient;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Serdeable
public record FeaturesUpdatedEvent(
  @NotBlank String recipientId,
  @NotNull List<@Valid Feature> features
) implements HasRecipientId {
  @Serdeable
  public static record Feature(
    @NotBlank String name,
    @NotNull FeatureStatus status
  ) {}

  @Serdeable
  public static enum FeatureStatus {
    ENABLED,
    DISABLED,
  }
}
