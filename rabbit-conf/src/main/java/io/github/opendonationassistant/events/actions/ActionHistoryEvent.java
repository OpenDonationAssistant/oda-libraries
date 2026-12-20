package io.github.opendonationassistant.events.actions;

import io.github.opendonationassistant.events.HasSource;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Serdeable
public record ActionHistoryEvent(
  @NotBlank String source,
  @NotBlank String originId,
  @NotNull List<@Valid ActionRequest> actions
)
  implements HasSource {
  @Serdeable
  public static record ActionRequest(
    @NotBlank String id,
    @NotBlank String actionId,
    @NotNull String name,
    Integer amount
  ) {}
}
