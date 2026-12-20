package io.github.opendonationassistant.events;

import io.github.opendonationassistant.commons.logging.ODALogger;
import io.micronaut.serde.ObjectMapper;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.util.Map;

public abstract class AbstractMessageHandler<T> implements MessageHandler<T> {

  private final ODALogger log = new ODALogger(this);
  private final ObjectMapper mapper;

  public AbstractMessageHandler(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public void handle(byte[] message) throws IOException {
    T payload = mapper.readValue(message, payloadClass());
    if (payload == null) {
      return;
    }
    log.info("Processing Message", Map.of("payload", payload));
    handle(payload);
  }

  public abstract void handle(T message) throws IOException;

  @Override
  public String type() {
    return payloadClass().getSimpleName();
  }

  @Override
  @SuppressWarnings("unchecked")
  public Class<T> payloadClass() {
    Class<?> current = getClass();
    while (current != null) {
      var genericSuperclass = current.getGenericSuperclass();
      if (
        genericSuperclass instanceof ParameterizedType parameterizedType &&
        parameterizedType.getRawType() == AbstractMessageHandler.class
      ) {
        return (Class<T>) parameterizedType.getActualTypeArguments()[0];
      }
      current = current.getSuperclass();
    }
    throw new IllegalStateException(
      "Cannot resolve payload class for " + getClass().getName()
    );
  }
}
