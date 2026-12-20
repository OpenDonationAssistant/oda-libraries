package io.github.opendonationassistant.events.recipient;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record ContributionReloadCommand(@NotNull String recipientId) {}
