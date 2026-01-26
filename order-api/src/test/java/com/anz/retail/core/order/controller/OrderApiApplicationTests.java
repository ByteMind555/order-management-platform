package com.anz.retail.core.order.controller;

import com.anz.retail.core.order.model.api.*;
import com.anz.retail.core.order.service.CustomerOrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerOrderController Unit Tests")
class CustomerOrderControllerTest {

    @Mock
    private CustomerOrderService orderService;

    @InjectMocks
    private CustomerOrderController customerOrderController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(customerOrderController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Should create order successfully and return 201 status")
    void testCreateOrder_Success() throws Exception {
        // Given
        OrderCreateRequest request = new OrderCreateRequest();
        request.setCustomerId(123L);
        List<OrderItemRequest> orderItemRequests = new ArrayList<>();
        OrderItemRequest orderItemRequest = new OrderItemRequest();
        orderItemRequest.setItemId(1000l);
        orderItemRequest.setQuantity(5);
        orderItemRequests.add(orderItemRequest);
        request.setItems(orderItemRequests);

        OrderResponse expectedResponse = new OrderResponse();
        expectedResponse.setId(1L);
        expectedResponse.setCustomerId(123L);
        expectedResponse.setStatus(OrderStatus.CREATED);
        expectedResponse.setTotalValue(BigDecimal.valueOf(99.99));
        expectedResponse.setCreatedAt(LocalDateTime.now());

        when(orderService.createOrder(any(OrderCreateRequest.class)))
                .thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(123L))
                .andExpect(jsonPath("$.status").value("CREATED"));

        verify(orderService).createOrder(any(OrderCreateRequest.class));
    }

    @Test
    @DisplayName("Should update order status successfully and return 200 status")
    void testUpdateOrderStatus_Success() throws Exception {
        // Given
        Long orderId = 1L;
        OrderStatusUpdateRequest request = new OrderStatusUpdateRequest();
        request.setStatus(OrderStatus.COMPLETED);

        OrderResponse expectedResponse = new OrderResponse();
        expectedResponse.setId(orderId);
        expectedResponse.setCustomerId(123L);
        expectedResponse.setStatus(OrderStatus.COMPLETED);
        expectedResponse.setTotalValue(BigDecimal.valueOf(99.99));
        expectedResponse.setCreatedAt(LocalDateTime.now());
        expectedResponse.setUpdatedAt(LocalDateTime.now());


        when(orderService.updateOrderStatus(eq(orderId), eq(OrderStatus.COMPLETED)))
                .thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(patch("/api/v1/orders/{orderId}", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(orderService).updateOrderStatus(orderId, OrderStatus.COMPLETED);
    }

    @Test
    @DisplayName("Should get order by ID successfully and return 200 status")
    void testGetOrder_Success() throws Exception {
        // Given
        Long orderId = 1L;
        OrderResponse expectedResponse = new OrderResponse();
        expectedResponse.setId(orderId);
        expectedResponse.setCustomerId(123L);
        expectedResponse.setStatus(OrderStatus.CREATED);
        expectedResponse.setTotalValue(BigDecimal.valueOf(99.99));
        expectedResponse.setCreatedAt(LocalDateTime.now());

        when(orderService.getOrder(orderId)).thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/orders/{orderId}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(123L))
                .andExpect(jsonPath("$.status").value("CREATED"));

        verify(orderService).getOrder(orderId);
    }

    @Test
    @DisplayName("Should return 400 when getting order with invalid ID")
    void testGetOrder_InvalidId() throws Exception {
        // Given
        Long orderId = -1L;

        when(orderService.getOrder(orderId))
                .thenThrow(new IllegalArgumentException("Invalid order ID"));

        // When & Then
        mockMvc.perform(get("/api/v1/orders/{orderId}", orderId))
                .andExpect(status().isBadRequest());

        verify(orderService).getOrder(orderId);
    }

    @Test
    @DisplayName("Should return 400 when order not found")
    void testGetOrder_NotFound() throws Exception {
        // Given
        Long orderId = 999L;

        when(orderService.getOrder(orderId))
                .thenThrow(new IllegalArgumentException("Order not found"));

        // When & Then
        mockMvc.perform(get("/api/v1/orders/{orderId}", orderId))
                .andExpect(status().isBadRequest());

        verify(orderService).getOrder(orderId);
    }

}