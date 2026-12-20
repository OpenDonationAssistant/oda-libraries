package io.github.opendonationassistant.events.config;

import io.github.opendonationassistant.commons.Amount;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public interface ConfigCommand {
  @Serdeable
  public static record PutKeyValue(
    @NotBlank String ownerId,
    @NotBlank String name,
    @NotBlank String key,
    Object value
  ) {}

  @Serdeable
  public static record UpsertAction(
    @NotBlank String recipientId,
    @NotBlank String id,
    @NotBlank String name,
    @NotNull @Valid Amount price,
    String category,
    String game,
    @NotNull Map<String, Object> payload
  ) {}

  @Serdeable
  public static record DeleteAction(
    @NotBlank String recipientId,
    @NotBlank String id
  ) {}
}
