package com.anz.retail.core.order.event.producer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "kafka.topic")
public class KafkaTopicProperties {

    private String orderNotification;

    public String getOrderNotification() {
        return orderNotification;
    }

    public void setOrderNotification(String orderNotification) {
        this.orderNotification = orderNotification;
    }
}
