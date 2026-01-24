package com.anz.retail.core.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.cloudevents.CloudEvent;
import io.cloudevents.jackson.JsonFormat;
import org.springframework.stereotype.Component;

@Component
public class OrderEventSerializer {

    private final ObjectMapper objectMapper;

    public OrderEventSerializer() {
        this.objectMapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .addModule(JsonFormat.getCloudEventJacksonModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
    }

    public byte[] serializePayload(Object payload) {
        try {
            return objectMapper.writeValueAsBytes(payload);
        } catch (Exception e) {
            throw new IllegalStateException("Payload serialization failed", e);
        }
    }

    public String serializeCloudEvent(CloudEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new IllegalStateException("CloudEvent serialization failed", e);
        }
    }
}
