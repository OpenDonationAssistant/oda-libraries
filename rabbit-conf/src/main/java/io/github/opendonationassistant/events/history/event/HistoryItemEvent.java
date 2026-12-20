package io.github.opendonationassistant.events.history.event;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.events.HasRecipientId;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

@Serdeable
public record HistoryItemEvent(
  @NotBlank String id,
  @NotBlank String type,
  @NotBlank String recipientId,
  @NotBlank String system,
  @Nullable String originId,
  @NotNull Instant timestamp,
  @Nullable String nickname,
  @Valid @Nullable Amount amount,
  @Nullable String message,
  @NotNull List<String> goals,
  @NotNull List<@Valid ActionRequest> actions,
  @Nullable Vote vote
)
  implements HasRecipientId {
  @Serdeable
  public static record ActionRequest(
    @NotBlank String id,
    @NotBlank String actionId,
    @NotBlank String name,
    Integer amount,
    Map<String, Object> payload
  ) {}

  @Serdeable
  public static record Vote(@Nullable String id, String name, Boolean isNew) {}
}
