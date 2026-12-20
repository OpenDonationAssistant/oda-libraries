package io.github.opendonationassistant.events.template;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Serdeable
public record DeletedTemplateEvent(
  @NotNull @Valid TemplateData data,
  @NotNull String recipientId
) implements HasRecipientId {
  @Serdeable
  public static record TemplateData(
    @NotBlank String id,
    @NotBlank String ownerId,
    @NotNull String widgetType,
    @NotBlank String showcase,
    @NotNull List<Map<String, Object>> properties,
    boolean deleted
  ) {}
}
