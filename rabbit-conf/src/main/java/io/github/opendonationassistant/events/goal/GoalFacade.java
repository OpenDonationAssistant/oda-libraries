package io.github.opendonationassistant.events.goal;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.commons.logging.ODALogger;
import io.github.opendonationassistant.rabbit.Exchange;
import io.micronaut.messaging.annotation.MessageHeader;
import io.micronaut.rabbitmq.annotation.Binding;
import io.micronaut.rabbitmq.annotation.RabbitClient;
import io.micronaut.serde.ObjectMapper;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Map;
import org.jspecify.annotations.Nullable;

@Singleton
public class GoalFacade {

  private final ODALogger log = new ODALogger(this);

  private final GoalCommandSender sender;
  private final ObjectMapper mapper;

  @Inject
  public GoalFacade(GoalCommandSender sender, ObjectMapper mapper) {
    this.sender = sender;
    this.mapper = mapper;
  }

  public void run(CountPaymentInSpecifiedGoalCommand command) {
    this.runCommand(command);
  }

  public void run(CountPaymentInDefaultGoalCommand command) {
    this.runCommand(command);
  }

  private void runCommand(Object command) {
    var commandName = command.getClass().getSimpleName();
    log.debug(commandName, Map.of("command", command));
    try {
      sender.sendCommand(commandName, mapper.writeValueAsBytes(command));
    } catch (IOException e) {
      log.error("Error while sending command", Map.of("error", e.getMessage()));
      throw new RuntimeException(e);
    }
  }

  @RabbitClient(Exchange.GOALS)
  public static interface GoalCommandSender {
    @Binding("command")
    void sendCommand(@MessageHeader String type, byte[] command);
  }

  @Serdeable
  public static record CountPaymentInDefaultGoalCommand(
    @NotBlank String paymentId,
    @NotBlank String recipientId,
    @NotNull @Valid Amount amount
  ) {}

  @Serdeable
  public static record CountPaymentInSpecifiedGoalCommand(
    @NotBlank String paymentId,
    @NotBlank String recipientId,
    @NotBlank String goalId,
    @NotNull @Valid Amount amount
  ) {}

  @Serdeable
  public static record CountPaymentInGoalWithModeAll(
    @NotNull String paymentId,
    @Nullable String recipientId,
    @NotNull @Valid Amount amount
  ) {}

  @Serdeable
  public static record SetDefaultGoalAmount(
    @NotNull String recipientId,
    @NotNull @Valid Amount amount
  ) {}
}
