package com.anz.retail.core.notifications.event.listener.deserializer;

import com.anz.retail.core.notifications.event.listener.payload.OrderNotificationPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class OrderNotificationPayloadDeserializer {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public OrderNotificationPayload deserialize(byte[] bytes) {
        try {
            return objectMapper.readValue(bytes, OrderNotificationPayload.class);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to deserialize OrderNotificationPayload", ex);
        }
    }
}
