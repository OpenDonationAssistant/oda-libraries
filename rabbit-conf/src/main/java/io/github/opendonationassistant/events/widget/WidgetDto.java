package io.github.opendonationassistant.events.widget;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Serdeable
public record WidgetDto(
  @NotNull String id,
  @NotNull String type,
  @NotNull Integer sortOrder,
  @NotNull String name,
  @NotNull String ownerId,
  @NotNull Map<String, Object> config,
  boolean enabled,
  boolean deleted,
  @NotNull List<String> tags
) {}
