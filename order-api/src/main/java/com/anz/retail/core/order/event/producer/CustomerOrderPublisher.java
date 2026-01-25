package com.anz.retail.core.order.event.producer;

import com.anz.retail.core.order.dao.entity.CustomerOrderEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class CustomerOrderPublisher {

    private final AtomicInteger counter = new AtomicInteger();

    private static final String TOPIC = "order-notification-topic";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public CustomerOrderPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(CustomerOrderEvent event) throws Exception {
        int attempt = counter.incrementAndGet();

        // Simulate publishing
//        if (attempt % 5 == 0) {
//            throw new Exception("Simulated failure");
//        }

        kafkaTemplate.send(
                TOPIC,
                event.getAggregateId().toString(), // key = customer/order id
                event.getPayload()
        ).get();
    }
}
