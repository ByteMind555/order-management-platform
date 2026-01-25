package com.anz.retail.core.notifications.event.listener.deserializer;

import io.cloudevents.CloudEvent;
import io.cloudevents.jackson.JsonFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;


@Component
public class CloudEventDeserializer {

    private final ObjectMapper objectMapper;

    public CloudEventDeserializer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(JsonFormat.getCloudEventJacksonModule());
    }

    public CloudEvent deserialize(byte[] bytes) {
        try {
            return objectMapper.readValue(bytes, CloudEvent.class);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to deserialize CloudEvent", ex);
        }
    }
}