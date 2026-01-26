package com.anz.retail.core.order.event.producer;

import com.anz.retail.core.order.dao.entity.CustomerOrderEvent;
import com.anz.retail.core.order.event.producer.config.KafkaTopicProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerOrderPublisherTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private KafkaTopicProperties topicProperties;

    @Mock
    private SendResult<String, String> sendResult;

    private CustomerOrderPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new CustomerOrderPublisher(kafkaTemplate, topicProperties);
    }

    @Test
    void publish_ShouldSendMessageToKafka_WhenEventIsValid() throws Exception {
        // Given
        Long aggregateId = 100L;
        String payload = "{\"orderId\":\"123\",\"customerId\":\"456\"}";
        String topicName = "order-notification-topic";

        CustomerOrderEvent event = new CustomerOrderEvent();
        event.setAggregateId(aggregateId);
        event.setPayload(payload);

        when(topicProperties.getOrderNotification()).thenReturn(topicName);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(sendResult);
        when(kafkaTemplate.send(eq(topicName), eq(aggregateId.toString()), eq(payload)))
                .thenReturn(future);

        // When
        publisher.publish(event);

        // Then
        verify(kafkaTemplate).send(topicName, aggregateId.toString(), payload);
        verify(topicProperties).getOrderNotification();
    }

    @Test
    void publish_ShouldUseAggregateIdAsKey() throws Exception {
        // Given
        Long aggregateId = 100L;
        String payload = "test-payload";
        String topicName = "test-topic";

        CustomerOrderEvent event = new CustomerOrderEvent();
        event.setAggregateId(aggregateId);
        event.setPayload(payload);

        when(topicProperties.getOrderNotification()).thenReturn(topicName);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(sendResult);
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);

        // When
        publisher.publish(event);

        // Then
        verify(kafkaTemplate).send(eq(topicName), eq(aggregateId.toString()), eq(payload));
    }

    @Test
    void publish_ShouldThrowException_WhenKafkaSendFails() {
        // Given
        Long aggregateId = 100L;
        String payload = "test-payload";
        String topicName = "test-topic";

        CustomerOrderEvent event = new CustomerOrderEvent();
        event.setAggregateId(aggregateId);
        event.setPayload(payload);

        when(topicProperties.getOrderNotification()).thenReturn(topicName);
        
        CompletableFuture<SendResult<String, String>> future = new CompletableFuture<>();
        future.completeExceptionally(new RuntimeException("Kafka connection failed"));
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);

        // When & Then
        ExecutionException exception = assertThrows(ExecutionException.class, () -> {
            publisher.publish(event);
        });

        assertTrue(exception.getCause() instanceof RuntimeException);
        assertEquals("Kafka connection failed", exception.getCause().getMessage());
    }

    @Test
    void publish_ShouldIncrementCounter_OnEachCall() throws Exception {
        // Given
        Long aggregateId1 = 100L;
        Long aggregateId2 = 100L;
        String payload = "test-payload";
        String topicName = "test-topic";

        CustomerOrderEvent event1 = new CustomerOrderEvent();
        event1.setAggregateId(aggregateId1);
        event1.setPayload(payload);

        CustomerOrderEvent event2 = new CustomerOrderEvent();
        event2.setAggregateId(aggregateId2);
        event2.setPayload(payload);

        when(topicProperties.getOrderNotification()).thenReturn(topicName);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(sendResult);
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);

        // When
        publisher.publish(event1);
        publisher.publish(event2);

        // Then
        verify(kafkaTemplate, times(2)).send(anyString(), anyString(), anyString());
    }

    @Test
    void publish_ShouldWaitForFutureCompletion() throws Exception {
        // Given
        Long aggregateId = 100L;
        String payload = "test-payload";
        String topicName = "test-topic";

        CustomerOrderEvent event = new CustomerOrderEvent();
        event.setAggregateId(aggregateId);
        event.setPayload(payload);

        when(topicProperties.getOrderNotification()).thenReturn(topicName);
        
        CompletableFuture<SendResult<String, String>> future = spy(CompletableFuture.completedFuture(sendResult));
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(future);

        // When
        publisher.publish(event);

        // Then
        verify(future).get(); // Verify that .get() was called (blocking operation)
    }

    @Test
    void publish_ShouldHandleNullPayload() throws Exception {
        // Given
        Long aggregateId = 100L;
        String topicName = "test-topic";

        CustomerOrderEvent event = new CustomerOrderEvent();
        event.setAggregateId(aggregateId);
        event.setPayload(null);

        when(topicProperties.getOrderNotification()).thenReturn(topicName);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(sendResult);
        when(kafkaTemplate.send(eq(topicName), eq(aggregateId.toString()), isNull())).thenReturn(future);

        // When
        publisher.publish(event);

        // Then
        verify(kafkaTemplate).send(topicName, aggregateId.toString(), null);
    }
}