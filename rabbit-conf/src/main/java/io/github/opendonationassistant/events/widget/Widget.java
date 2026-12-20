package io.github.opendonationassistant.events.widget;

import io.micronaut.core.util.StringUtils;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

@Serdeable
public record Widget(
  @NotBlank String id,
  @NotBlank String type,
  @NotNull Integer sortOrder,
  @NotNull String name,
  @NotNull Boolean enabled,
  @NotBlank String ownerId,
  @NotNull Boolean deleted,
  @NotNull @Valid WidgetConfig config
) {

  @Serdeable
  public record WidgetConfig(
    @NotNull List<@Valid WidgetProperty> properties
  ) {
    public Optional<WidgetProperty> getProperty(String name) {
      if (StringUtils.isEmpty(name)) {
        return Optional.empty();
      }
      return properties()
        .stream()
        .filter(prop -> name.equals(prop.name()))
        .findFirst();
    }

    public <T> Optional<T> getValue(String name) {
      return this.getProperty(name).map(it -> (T) it);
    }
  }

  @Serdeable
  public record WidgetProperty(
    @NotNull String name,
    @Nullable String displayName,
    @Nullable String type,
    @Nullable Object value
  ) {}
}
