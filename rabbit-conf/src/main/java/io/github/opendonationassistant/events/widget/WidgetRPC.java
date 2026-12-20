package io.github.opendonationassistant.events.widget;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public interface WidgetRPC {
  @Serdeable
  public static record CreateWidgetRequest(
    @NotBlank String type,
    @NotBlank String recipientId
  ) {}

  @Serdeable
  public static record SetWidgetConfig(
    @NotBlank String widgetId,
    @NotNull Map<String, Object> config
  ) {}

  @Serdeable
  public static record WidgetConfigRequest(
    @Nullable String widgetId,
    @Nullable String widgetType
  ) {}
}
