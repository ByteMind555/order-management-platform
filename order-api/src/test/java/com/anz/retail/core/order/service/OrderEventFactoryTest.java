package com.anz.retail.core.order.service;

import com.anz.retail.core.order.dao.entity.CustomerOrder;
import com.anz.retail.core.order.dao.entity.CustomerOrderItem;
import io.cloudevents.CloudEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderEventFactoryTest {

    private OrderEventFactory eventFactory;

    @BeforeEach
    void setUp() {
        eventFactory = new OrderEventFactory();
    }

    @Test
    void buildOrderCreatedEvent_ShouldCreateCloudEventWithCorrectType() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = "{\"orderId\":\"123\"}".getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event);
        assertEquals("com.anz.order.notification.created", event.getType());
    }

    @Test
    void buildOrderCreatedEvent_ShouldSetCorrectSource() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event.getSource());
        assertEquals(URI.create("order-service"), event.getSource());
    }

    @Test
    void buildOrderCreatedEvent_ShouldGenerateUniqueId() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event1 = eventFactory.buildOrderCreatedEvent(order, items, payload);
        CloudEvent event2 = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event1.getId());
        assertNotNull(event2.getId());
        assertNotEquals(event1.getId(), event2.getId());
        
        // Verify ID is valid UUID format
        assertDoesNotThrow(() -> UUID.fromString(event1.getId()));
        assertDoesNotThrow(() -> UUID.fromString(event2.getId()));
    }

    @Test
    void buildOrderCreatedEvent_ShouldSetDataContentType() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertEquals("application/json", event.getDataContentType());
    }

    @Test
    void buildOrderCreatedEvent_ShouldIncludePayloadData() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        String payloadString = "{\"orderId\":\"123\",\"customerId\":\"456\"}";
        byte[] payload = payloadString.getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event.getData());
        assertArrayEquals(payload, event.getData().toBytes());
        assertEquals(payloadString, new String(event.getData().toBytes(), StandardCharsets.UTF_8));
    }

    @Test
    void buildOrderCreatedEvent_ShouldSetTimestamp() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);
        OffsetDateTime beforeCreation = OffsetDateTime.now();

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event.getTime());
        assertTrue(event.getTime().isAfter(beforeCreation) || event.getTime().isEqual(beforeCreation));
        assertTrue(event.getTime().isBefore(OffsetDateTime.now().plusSeconds(1)));
    }

    @Test
    void buildOrderCreatedEvent_ShouldUseCloudEventsV1Spec() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertEquals("1.0", event.getSpecVersion().toString());
    }

    @Test
    void buildOrderCreatedEvent_ShouldHandleEmptyPayload() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = new byte[0];

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event);
        assertNotNull(event.getData());
        assertEquals(0, event.getData().toBytes().length);
    }

    @Test
    void buildOrderCreatedEvent_ShouldHandleEmptyItemsList() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = new ArrayList<>();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event);
        assertEquals("com.anz.order.notification.created", event.getType());
    }

    @Test
    void buildOrderCreatedEvent_ShouldHandleLargePayload() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        
        // Create large payload (1MB)
        StringBuilder largeJson = new StringBuilder("{\"data\":\"");
        for (int i = 0; i < 100000; i++) {
            largeJson.append("x");
        }
        largeJson.append("\"}");
        byte[] payload = largeJson.toString().getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event);
        assertNotNull(event.getData());
        assertTrue(event.getData().toBytes().length > 100000);
    }

    @Test
    void buildOrderCreatedEvent_ShouldHandleNullOrder() {
        // Given
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(null, items, payload);

        // Then
        assertNotNull(event);
        assertEquals("com.anz.order.notification.created", event.getType());
    }

    @Test
    void buildOrderCreatedEvent_ShouldHandleNullItems() {
        // Given
        CustomerOrder order = createMockOrder();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, null, payload);

        // Then
        assertNotNull(event);
        assertEquals("com.anz.order.notification.created", event.getType());
    }

    @Test
    void buildOrderCreatedEvent_ShouldCreateMultipleEventsSuccessfully() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        byte[] payload = "{}".getBytes(StandardCharsets.UTF_8);

        // When
        List<CloudEvent> events = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            events.add(eventFactory.buildOrderCreatedEvent(order, items, payload));
        }

        // Then
        assertEquals(10, events.size());
        // Verify all events have unique IDs
        long uniqueIds = events.stream()
                .map(CloudEvent::getId)
                .distinct()
                .count();
        assertEquals(10, uniqueIds);
    }

    @Test
    void buildOrderCreatedEvent_ShouldHandleSpecialCharactersInPayload() {
        // Given
        CustomerOrder order = createMockOrder();
        List<CustomerOrderItem> items = createMockItems();
        String specialChars = "{\"name\":\"Test™\",\"emoji\":\"😀\",\"unicode\":\"\\u00A9\"}";
        byte[] payload = specialChars.getBytes(StandardCharsets.UTF_8);

        // When
        CloudEvent event = eventFactory.buildOrderCreatedEvent(order, items, payload);

        // Then
        assertNotNull(event);
        assertNotNull(event.getData());
        String retrievedPayload = new String(event.getData().toBytes(), StandardCharsets.UTF_8);
        assertEquals(specialChars, retrievedPayload);
    }

    // Helper methods

    private CustomerOrder createMockOrder() {
        CustomerOrder order = new CustomerOrder();
        order.setOrderId(100L);
        return order;
    }

    private List<CustomerOrderItem> createMockItems() {
        List<CustomerOrderItem> items = new ArrayList<>();
        CustomerOrderItem item = new CustomerOrderItem();
        items.add(item);
        return items;
    }
}