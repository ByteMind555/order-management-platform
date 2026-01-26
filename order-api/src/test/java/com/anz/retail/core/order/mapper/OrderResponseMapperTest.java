package com.anz.retail.core.order.mapper;

import com.anz.retail.core.order.dao.entity.*;
import com.anz.retail.core.order.model.api.OrderItemResponse;
import com.anz.retail.core.order.model.api.OrderResponse;
import com.anz.retail.core.order.model.api.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderResponseMapperTest {

    private OrderResponseMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new OrderResponseMapper();
    }

    @Test
    void toOrderResponse_ShouldReturnNull_WhenCustomerOrderIsNull() {
        // When
        OrderResponse response = mapper.toOrderResponse(null);

        // Then
        assertNull(response);
    }

    @Test
    void toOrderResponse_ShouldMapAllFields_WhenCustomerOrderIsValid() {
        // Given
        Long orderId = 100L;
        Long customerId = 200L;
        BigDecimal totalValue = new BigDecimal("150.00");
        LocalDateTime timeCreated = LocalDateTime.now().minusDays(1);
        LocalDateTime timeUpdated = LocalDateTime.now();

        CustomerOrder customerOrder = createCustomerOrder(
                orderId, customerId, totalValue,
                com.anz.retail.core.order.dao.entity.OrderStatus.CREATED, timeCreated, timeUpdated
        );

        // When
        OrderResponse response = mapper.toOrderResponse(customerOrder);

        // Then
        assertNotNull(response);
        assertEquals(orderId, response.getId());
        assertEquals(customerId, response.getCustomerId());
        assertEquals(totalValue, response.getTotalValue());
        assertEquals(OrderStatus.CREATED, response.getStatus());
        assertEquals(timeCreated, response.getCreatedAt());
        assertEquals(timeUpdated, response.getUpdatedAt());
    }

    @Test
    void toOrderResponse_ShouldMapOrderItems_WhenOrderHasItems() {
        // Given
        CustomerOrder customerOrder = createCustomerOrderWithItems();

        // When
        OrderResponse response = mapper.toOrderResponse(customerOrder);

        // Then
        assertNotNull(response);
        assertNotNull(response.getItems());
        assertEquals(2, response.getItems().size());

        OrderItemResponse item1 = response.getItems().get(0);
        assertEquals(100, item1.getItemId());
        assertEquals("Product A", item1.getItemDescription());
        assertEquals(2, item1.getQuantity());
        assertEquals(new BigDecimal("25.00"), item1.getUnitPrice());
        assertEquals(new BigDecimal("50.00"), item1.getTotalCost());

        OrderItemResponse item2 = response.getItems().get(1);
        assertEquals(100, item2.getItemId());
        assertEquals("Product B", item2.getItemDescription());
        assertEquals(1, item2.getQuantity());
        assertEquals(new BigDecimal("100.00"), item2.getUnitPrice());
        assertEquals(new BigDecimal("100.00"), item2.getTotalCost());
    }

    @Test
    void toOrderResponse_ShouldReturnEmptyItemsList_WhenOrderHasNoItems() {
        // Given
        CustomerOrder customerOrder = createCustomerOrder(
                100L, 200L,
                BigDecimal.ZERO, com.anz.retail.core.order.dao.entity.OrderStatus.CREATED,
                LocalDateTime.now(), LocalDateTime.now()
        );
        customerOrder.setOrderItems(new ArrayList<>());

        // When
        OrderResponse response = mapper.toOrderResponse(customerOrder);

        // Then
        assertNotNull(response);
        assertNotNull(response.getItems());
        assertTrue(response.getItems().isEmpty());
    }

    @Test
    void toOrderResponse_ShouldMapDifferentOrderStatuses() {
        // Test PENDING
        CustomerOrder pendingOrder = createCustomerOrder(
                100L, 200L,
                BigDecimal.TEN, com.anz.retail.core.order.dao.entity.OrderStatus.CREATED,
                LocalDateTime.now(), LocalDateTime.now()
        );
        OrderResponse pendingResponse = mapper.toOrderResponse(pendingOrder);
        assertEquals(OrderStatus.CREATED, pendingResponse.getStatus());

        // Test CONFIRMED
        CustomerOrder confirmedOrder = createCustomerOrder(
                100L, 200L,
                BigDecimal.TEN, com.anz.retail.core.order.dao.entity.OrderStatus.COMPLETED,
                LocalDateTime.now(), LocalDateTime.now()
        );
        OrderResponse confirmedResponse = mapper.toOrderResponse(confirmedOrder);
        assertEquals(OrderStatus.COMPLETED, confirmedResponse.getStatus());

        // Test CANCELLED
        CustomerOrder cancelledOrder = createCustomerOrder(
                100L, 200L,
                BigDecimal.TEN, com.anz.retail.core.order.dao.entity.OrderStatus.CANCELLED,
                LocalDateTime.now(), LocalDateTime.now()
        );
        OrderResponse cancelledResponse = mapper.toOrderResponse(cancelledOrder);
        assertEquals(OrderStatus.CANCELLED, cancelledResponse.getStatus());
    }

    @Test
    void toOrderResponse_ShouldHandleZeroTotalValue() {
        // Given
        CustomerOrder customerOrder = createCustomerOrder(
                100L, 200L,
                BigDecimal.ZERO, com.anz.retail.core.order.dao.entity.OrderStatus.CREATED,
                LocalDateTime.now(), LocalDateTime.now()
        );

        // When
        OrderResponse response = mapper.toOrderResponse(customerOrder);

        // Then
        assertNotNull(response);
        assertEquals(BigDecimal.ZERO, response.getTotalValue());
    }

    @Test
    void toOrderResponse_ShouldHandleLargeNumberOfItems() {
        // Given
        CustomerOrder customerOrder = createCustomerOrderWithMultipleItems(100);

        // When
        OrderResponse response = mapper.toOrderResponse(customerOrder);

        // Then
        assertNotNull(response);
        assertEquals(100, response.getItems().size());
    }

    @Test
    void toOrderResponse_ShouldPreserveItemOrder() {
        // Given
        CustomerOrder customerOrder = createCustomerOrderWithItems();

        // When
        OrderResponse response = mapper.toOrderResponse(customerOrder);

        // Then
        assertNotNull(response);
        assertEquals("Product A", response.getItems().get(0).getItemDescription());
        assertEquals("Product B", response.getItems().get(1).getItemDescription());
    }

    // Helper methods

    private CustomerOrder createCustomerOrder(Long orderId, Long customerId,
                                             BigDecimal totalValue, com.anz.retail.core.order.dao.entity.OrderStatus status,
                                             LocalDateTime timeCreated, LocalDateTime timeUpdated) {
        CustomerOrder order = new CustomerOrder();
        order.setOrderId(orderId);
        order.setTotalValue(totalValue);
        order.setStatus(status);
        order.setTimeCreated(timeCreated);
        order.setTimeUpdated(timeUpdated);
        order.setOrderItems(new ArrayList<>());

        Customer customer = new Customer();
        customer.setCustomerId(customerId);
        order.setCustomer(customer);

        return order;
    }

    private CustomerOrder createCustomerOrderWithItems() {
        CustomerOrder order = createCustomerOrder(
                100L, 200L,
                new BigDecimal("150.00"), com.anz.retail.core.order.dao.entity.OrderStatus.CREATED,
                LocalDateTime.now(), LocalDateTime.now()
        );

        List<CustomerOrderItem> orderItems = new ArrayList<>();

        // Item 1
        OrderItem item1 = new OrderItem();
        item1.setItemId(100L);
        item1.setItemDescription("Product A");

        CustomerOrderItem orderItem1 = new CustomerOrderItem();
        orderItem1.setItem(item1);
        orderItem1.setQuantity(2);
        orderItem1.setUnitPrice(new BigDecimal("25.00"));
        orderItem1.setTotalCost(new BigDecimal("50.00"));

        // Item 2
        OrderItem item2 = new OrderItem();
        item2.setItemId(100L);
        item2.setItemDescription("Product B");

        CustomerOrderItem orderItem2 = new CustomerOrderItem();
        orderItem2.setItem(item2);
        orderItem2.setQuantity(1);
        orderItem2.setUnitPrice(new BigDecimal("100.00"));
        orderItem2.setTotalCost(new BigDecimal("100.00"));

        orderItems.add(orderItem1);
        orderItems.add(orderItem2);
        order.setOrderItems(orderItems);

        return order;
    }

    private CustomerOrder createCustomerOrderWithMultipleItems(int itemCount) {
        CustomerOrder order = createCustomerOrder(
                100L, 200L,
                new BigDecimal("1000.00"), com.anz.retail.core.order.dao.entity.OrderStatus.CREATED,
                LocalDateTime.now(), LocalDateTime.now()
        );

        List<CustomerOrderItem> orderItems = new ArrayList<>();
        for (int i = 0; i < itemCount; i++) {
            OrderItem item = new OrderItem();
            item.setItemId(100L);
            item.setItemDescription("Product " + i);

            CustomerOrderItem orderItem = new CustomerOrderItem();
            orderItem.setItem(item);
            orderItem.setQuantity(1);
            orderItem.setUnitPrice(new BigDecimal("10.00"));
            orderItem.setTotalCost(new BigDecimal("10.00"));

            orderItems.add(orderItem);
        }
        order.setOrderItems(orderItems);

        return order;
    }
}

