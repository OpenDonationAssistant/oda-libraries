package io.github.opendonationassistant.events.history;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;

@Serdeable
public record DumpHistoryRequest(
  @NotBlank String recipientId,
  @Nullable Instant from,
  @Nullable List<String> events
) {
  public DumpHistoryRequest(String recipientId, @Nullable Instant from) {
    this(recipientId, from, null);
  }
}
