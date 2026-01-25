package com.anz.retail.core.order.event.producer;

import com.anz.retail.core.order.dao.entity.CustomerOrderEvent;
import com.anz.retail.core.order.event.producer.config.KafkaTopicProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class CustomerOrderPublisher {

    private final AtomicInteger counter = new AtomicInteger();

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final KafkaTopicProperties topicProperties;
    
    public CustomerOrderPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                  KafkaTopicProperties topicProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicProperties = topicProperties;
    }

    public void publish(CustomerOrderEvent event) throws Exception {
        int attempt = counter.incrementAndGet();

        // Simulate publishing Failure
//        if (attempt % 5 == 0) {
//            throw new Exception("Simulated failure");
//        }

        kafkaTemplate.send(
                topicProperties.getOrderNotification(),
                event.getAggregateId().toString(), // key = customer/order id
                event.getPayload()
        ).get();
    }
}
