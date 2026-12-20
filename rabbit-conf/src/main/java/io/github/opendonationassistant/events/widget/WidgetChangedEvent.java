package io.github.opendonationassistant.events.widget;

import io.github.opendonationassistant.events.HasSource;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

@Serdeable
public record WidgetChangedEvent(
  @NotBlank String type,
  @NotNull @Valid Widget widget,
  @NotBlank String source,
  @Nullable String originId
)
  implements HasSource {}
