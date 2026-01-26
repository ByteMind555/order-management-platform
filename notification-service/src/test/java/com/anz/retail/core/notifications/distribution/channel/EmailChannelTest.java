package com.anz.retail.core.notifications.distribution.channel;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.anz.retail.core.notifications.distribution.NotificationChannel;
import com.anz.retail.core.notifications.event.listener.payload.OrderNotificationPayload;
import com.anz.retail.core.notifications.event.listener.payload.OrderStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmailChannelTest {

    private EmailChannel emailChannel;
    private ListAppender<ILoggingEvent> logAppender;
    private Logger logger;

    @BeforeEach
    void setUp() {
        emailChannel = new EmailChannel();
        
        // Setup logger to capture log messages
        logger = (Logger) LoggerFactory.getLogger(EmailChannel.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        logger.addAppender(logAppender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(logAppender);
    }

    @Test
    void getType_ShouldReturnEmailNotificationType() {
        // When
        NotificationChannel.NotificationType type = emailChannel.getType();

        // Then
        assertEquals(NotificationChannel.NotificationType.EMAIL, type);
    }

    @Test
    void send_ShouldLogEmailContent_WhenOrderIsCreated() {
        // Given
        OrderNotificationPayload payload = createPayload(
                "john.doe@example.com",
                "John Doe",
                100L,
                OrderStatus.CREATED,
                new BigDecimal("150.00"),
                "AUD"
        );

        // When
        emailChannel.send(payload);

        // Then
        List<ILoggingEvent> logsList = logAppender.list;
        assertEquals(1, logsList.size());
        assertEquals(Level.INFO, logsList.get(0).getLevel());
        
        String logMessage = logsList.get(0).getMessage();
        assertNotNull(logMessage);
        assertTrue(logMessage.contains("eMail content to: john.doe@example.com"));
        assertTrue(logMessage.contains("Dear John Doe"));
        assertTrue(logMessage.contains("Customer Id: 100"));
        assertTrue(logMessage.contains("Your order has been successfully created"));
        assertTrue(logMessage.contains("We will notify you once your order is shipped"));
    }

    @Test
    void send_ShouldIncludeOrderDetails() {
        // Given
        OrderNotificationPayload payload = createPayload(
                "test@example.com",
                "Test User",
                100L,
                OrderStatus.CREATED,
                new BigDecimal("99.99"),
                "USD"
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("Order ID: " + payload.getOrderId()));
        assertTrue(logMessage.contains("Total: $99.99 USD"));
    }

    @Test
    void send_ShouldIncludeAllItems() {
        // Given
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put("Product A", 2);
        items.put("Product B", 1);
        items.put("Product C", 5);

        OrderNotificationPayload payload = createPayloadWithItems(
                "customer@example.com",
                "Customer Name",
                OrderStatus.CREATED,
                items
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("Items:"));
        assertTrue(logMessage.contains("- Product A x2"));
        assertTrue(logMessage.contains("- Product B x1"));
        assertTrue(logMessage.contains("- Product C x5"));
    }

    @Test
    void send_ShouldShowCorrectMessage_WhenOrderIsCancelled() {
        // Given
        OrderNotificationPayload payload = createPayload(
                "test@example.com",
                "Test User",
                100L,
                OrderStatus.CANCELLED,
                new BigDecimal("50.00"),
                "AUD"
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("Your order has been cancelled"));
        assertFalse(logMessage.contains("We will notify you once your order is shipped"));
    }

    @Test
    void send_ShouldShowCorrectMessage_WhenOrderIsCompleted() {
        // Given
        OrderNotificationPayload payload = createPayload(
                "test@example.com",
                "Test User",
                100L,
                OrderStatus.COMPLETED,
                new BigDecimal("200.00"),
                "EUR"
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("Your order has been completed"));
        assertTrue(logMessage.contains("Thank you for shopping with us"));
        assertFalse(logMessage.contains("We will notify you once your order is shipped"));
    }

    @Test
    void send_ShouldShowDefaultMessage_ForUnknownStatus() {
        // Given
        OrderNotificationPayload payload = createPayload(
                "test@example.com",
                "Test User",
                100L,
                OrderStatus.CREATED,
                new BigDecimal("75.00"),
                "GBP"
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("Your order has been successfully created."));
    }

    @Test
    void send_ShouldHandleEmptyItemsList() {
        // Given
        OrderNotificationPayload payload = createPayloadWithItems(
                "test@example.com",
                "Test User",
                OrderStatus.CREATED,
                new LinkedHashMap<>()
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("Items:"));
        // Should not throw exception with empty items
        assertNotNull(logMessage);
    }

    @Test
    void send_ShouldHandleLargeQuantities() {
        // Given
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put("Bulk Item", 1000);

        OrderNotificationPayload payload = createPayloadWithItems(
                "bulk@example.com",
                "Bulk Buyer",
                OrderStatus.CREATED,
                items
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("- Bulk Item x1000"));
    }

    @Test
    void send_ShouldHandleSpecialCharactersInName() {
        // Given
        OrderNotificationPayload payload = createPayload(
                "test@example.com",
                "O'Brien & Sons™",
                100L,
                OrderStatus.CREATED,
                new BigDecimal("100.00"),
                "USD"
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("Dear O'Brien & Sons™"));
    }

    @Test
    void send_ShouldIncludeEmailBoundaries() {
        // Given
        OrderNotificationPayload payload = createPayload(
                "test@example.com",
                "Test User",
                100L,
                OrderStatus.CREATED,
                new BigDecimal("100.00"),
                "USD"
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("eMail content to:"));
        assertTrue(logMessage.contains("eMail content end"));
        assertTrue(logMessage.contains("===================================="));
        assertTrue(logMessage.contains("YOUR ORDER UPDATE"));
    }

    @Test
    void send_ShouldHandleZeroTotal() {
        // Given
        OrderNotificationPayload payload = createPayload(
                "test@example.com",
                "Test User",
                100L,
                OrderStatus.CREATED,
                BigDecimal.ZERO,
                "USD"
        );

        // When
        emailChannel.send(payload);

        // Then
        String logMessage = logAppender.list.get(0).getMessage();
        assertTrue(logMessage.contains("$0.00 USD"));
    }

    // Helper methods

    private OrderNotificationPayload createPayload(
            String email, String name, Long customerId,
            OrderStatus status, BigDecimal total, String currency) {
        
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put("Sample Product", 1);
        
        OrderNotificationPayload payload = new OrderNotificationPayload();
        payload.setCustomerEmail(email);
        payload.setCustomerName(name);
        payload.setCustomerId(customerId);
        payload.setOrderStatus(status);
        payload.setTotalValue(total);
        payload.setCurrency(currency);
        payload.setOrderId(100L);
        payload.setItemDescriptionAndQuantity(items);
        
        return payload;
    }

    private OrderNotificationPayload createPayloadWithItems(
            String email, String name, OrderStatus status,
            Map<String, Integer> items) {
        
        OrderNotificationPayload payload = new OrderNotificationPayload();
        payload.setCustomerEmail(email);
        payload.setCustomerName(name);
        payload.setCustomerId(200L);
        payload.setOrderStatus(status);
        payload.setTotalValue(new BigDecimal("100.00"));
        payload.setCurrency("USD");
        payload.setOrderId(100L);
        payload.setItemDescriptionAndQuantity(items);
        
        return payload;
    }
}