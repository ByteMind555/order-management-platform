package com.anz.retail.core.order.service;

import com.anz.retail.core.order.dao.entity.Customer;
import com.anz.retail.core.order.dao.entity.CustomerOrder;
import com.anz.retail.core.order.dao.entity.CustomerOrderItem;
import com.anz.retail.core.order.dao.repository.CustomerRepository;
import com.anz.retail.core.order.mapper.OrderResponseMapper;
import com.anz.retail.core.order.model.api.OrderCreateRequest;
import com.anz.retail.core.order.model.api.OrderListResponse;
import com.anz.retail.core.order.model.api.OrderResponse;
import com.anz.retail.core.order.model.api.OrderStatus;
import com.anz.retail.core.order.state.OrderStatusTransitionValidator;
import com.anz.retail.core.order.validation.OrderRequestValidator;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerOrderService {

    private final CustomerRepository customerRepository;
    private final OrderPricingService pricingService;
    private final OrderPersistenceService persistenceService;
    private final OrderOutboxService outboxService;
    private final OrderResponseMapper orderResponseMapper;
    private final OrderStatusTransitionValidator orderStatusTransitionValidator;
    private final OrderRequestValidator orderRequestValidator;

    public CustomerOrderService(
            CustomerRepository customerRepository,
            OrderPricingService pricingService,
            OrderPersistenceService persistenceService,
            OrderOutboxService outboxService,
            OrderResponseMapper orderResponseMapper,
            OrderStatusTransitionValidator orderStatusTransitionValidator,
            OrderRequestValidator orderRequestValidator) {
        this.customerRepository = customerRepository;
        this.pricingService = pricingService;
        this.persistenceService = persistenceService;
        this.outboxService = outboxService;
        this.orderResponseMapper = orderResponseMapper;
        this.orderStatusTransitionValidator = orderStatusTransitionValidator;
        this.orderRequestValidator = orderRequestValidator;
    }

    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        orderRequestValidator.validate(request);
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        BigDecimal totalValue = pricingService.calculateTotal(request);

        CustomerOrder order = persistenceService.createOrder(customer, totalValue);
        List<CustomerOrderItem> items =
                persistenceService.createOrderItems(order, request.getItems());
        order.setOrderItems(items);
        outboxService.createOrderEvent(order, OrderStatus.CREATED);

        OrderResponse orderResponse = orderResponseMapper.toOrderResponse(order);
        return orderResponse;
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus)  {

        CustomerOrder customerOrder = persistenceService.getCustomerOrder(orderId);

        orderStatusTransitionValidator.validate(OrderStatus.valueOf(customerOrder.getStatus().name()), newStatus);

        CustomerOrder customerOrderUpdated = persistenceService.updateOrder(customerOrder, com.anz.retail.core.order.dao.entity.OrderStatus.valueOf(newStatus.name()));

        outboxService.createOrderEvent(customerOrderUpdated, newStatus);

        OrderResponse orderResponse = orderResponseMapper.toOrderResponse(customerOrderUpdated);
        return orderResponse;
    }

    public OrderResponse getOrder(Long orderId) {
        CustomerOrder customerOrder = persistenceService.getCustomerOrder(orderId);
        OrderResponse orderResponse = orderResponseMapper.toOrderResponse(customerOrder);
        return orderResponse;
    }

    public OrderListResponse searchOrders(OrderStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<CustomerOrder> orderPage;
        if (status != null) {
            orderPage = persistenceService.getCustomerOrders(com.anz.retail.core.order.dao.entity.OrderStatus.valueOf(status.name()), pageable);
        } else {
            orderPage = persistenceService.getCustomerOrders(pageable);
        }

        List<OrderResponse> orderResponses = orderPage.getContent()
                .stream()
                .map(orderResponseMapper::toOrderResponse)
                .collect(Collectors.toList());

        return new OrderListResponse(
                orderPage.getTotalElements(),
                orderPage.getTotalPages(),
                orderPage.getNumber(),
                orderPage.getSize(),
                orderResponses);
    }
}
