package io.github.opendonationassistant.events.history.event;

import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.jspecify.annotations.Nullable;

@Serdeable
public record DeletedHistoryItem(
  @NotBlank String historyItemId,
  @NotBlank String recipientId,
  @NotBlank String system,
  @Nullable String originId,
  @NotNull List<@Valid Goal> goals
)
  implements HasRecipientId {
  @Serdeable
  public static record Goal(@NotBlank String goalId) {}
}
