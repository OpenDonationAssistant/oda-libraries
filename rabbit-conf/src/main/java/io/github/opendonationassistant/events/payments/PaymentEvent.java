package io.github.opendonationassistant.events.payments;

import io.github.opendonationassistant.commons.Amount;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

@Serdeable
public record PaymentEvent(
  @NotBlank String id,
  String nickname,
  String cleanNickname,
  String message,
  String cleanMessage,
  @NotBlank String recipientId,
  @NotNull @Valid Amount amount,
  @NotNull List<String> attachments,
  @Nullable String goal,
  @NotNull Instant authorizationTimestamp,
  @NotNull List<@Valid ActionRequest> actions,
  @Valid @Nullable Vote vote
) {
  @Serdeable
  public static record ActionRequest(
    @NotBlank String id,
    @NotBlank String actionId,
    @NotNull Integer amount,
    @NotNull Map<String, Object> payload
  ) {}

  @Serdeable
  public static record Vote(
    @Nullable String id,
    @Nullable String name,
    @NotNull Boolean isNew
  ) {}
}
