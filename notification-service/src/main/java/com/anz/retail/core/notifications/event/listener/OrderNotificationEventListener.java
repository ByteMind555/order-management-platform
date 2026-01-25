package com.anz.retail.core.notifications.event.listener;

import com.anz.retail.core.notifications.event.listener.deserializer.CloudEventDeserializer;
import com.anz.retail.core.notifications.event.listener.deserializer.OrderNotificationPayloadDeserializer;
import com.anz.retail.core.notifications.event.listener.payload.OrderNotificationPayload;
import com.anz.retail.core.notifications.service.NotificationService;
import io.cloudevents.CloudEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class OrderNotificationEventListener {

    private final CloudEventDeserializer cloudEventDeserializer;
    private final OrderNotificationPayloadDeserializer payloadDeserializer;
    private final NotificationService notificationService;

    public OrderNotificationEventListener(
            CloudEventDeserializer cloudEventDeserializer,
            OrderNotificationPayloadDeserializer payloadDeserializer,
            NotificationService notificationService) {

        this.cloudEventDeserializer = cloudEventDeserializer;
        this.payloadDeserializer = payloadDeserializer;
        this.notificationService = notificationService;
    }

    @KafkaListener(
            topics = "order-notification-topic",
            groupId = "notification-service-group"
    )
    public void consume(byte[] message, Acknowledgment ack) {

        CloudEvent cloudEvent = cloudEventDeserializer.deserialize(message);

        if (cloudEvent.getData() == null) {
            throw new IllegalStateException("CloudEvent data is null");
        }

        OrderNotificationPayload payload =
                payloadDeserializer.deserialize(cloudEvent.getData().toBytes());

        notificationService.sendNotification(payload);

        ack.acknowledge();
    }
}