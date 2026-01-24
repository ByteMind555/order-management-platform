package com.anz.retail.core.order.service;

import com.anz.retail.core.order.dao.entity.CustomerOrder;
import com.anz.retail.core.order.dao.entity.CustomerOrderItem;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class OrderEventFactory {

    public CloudEvent buildOrderCreatedEvent(
            CustomerOrder order,
            List<CustomerOrderItem> items,
            byte[] payload) {

        return CloudEventBuilder.v1()
                .withId(UUID.randomUUID().toString())
                .withSource(URI.create("order-service"))
                .withType("com.anz.order.notification.created")
                .withTime(OffsetDateTime.now())
                .withDataContentType("application/json")
                .withData(payload)
                .build();
    }
}
