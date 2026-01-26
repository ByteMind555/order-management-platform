package com.anz.retail.core.order.service;

import com.anz.retail.core.order.dao.entity.*;
import com.anz.retail.core.order.dao.repository.CustomerOrderItemRepository;
import com.anz.retail.core.order.dao.repository.CustomerOrderRepository;
import com.anz.retail.core.order.dao.repository.OrderItemRepository;
import com.anz.retail.core.order.exception.OrderNotFoundException;
import com.anz.retail.core.order.model.api.OrderItemRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderPersistenceService {

    private final CustomerOrderRepository orderRepository;
    private final CustomerOrderItemRepository itemRepository;
    private final OrderItemRepository catalogRepository;

    public OrderPersistenceService(
            CustomerOrderRepository orderRepository,
            CustomerOrderItemRepository itemRepository,
            OrderItemRepository catalogRepository) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.catalogRepository = catalogRepository;
    }

    public CustomerOrder createOrder(Customer customer, BigDecimal totalValue) {
        CustomerOrder order = new CustomerOrder();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);
        order.setTotalValue(totalValue);
        order.setCurrency("NZD");
        order.setTimeCreated(LocalDateTime.now());
        order.setTimeUpdated(LocalDateTime.now());
        return orderRepository.save(order);
    }

    public List<CustomerOrderItem> createOrderItems(
            CustomerOrder order, List<OrderItemRequest> requests) {

        List<CustomerOrderItem> items = new ArrayList<>();

        for (OrderItemRequest req : requests) {
            OrderItem catalogItem = catalogRepository.findById(req.getItemId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Item not found: " + req.getItemId()));

            CustomerOrderItem item = new CustomerOrderItem();
            item.setOrder(order);
            item.setItem(catalogItem);
            item.setQuantity(req.getQuantity());
            item.setUnitPrice(catalogItem.getCurrentPrice());
            item.setTotalCost(
                    catalogItem.getCurrentPrice()
                            .multiply(BigDecimal.valueOf(req.getQuantity())));
            item.setCurrency("NZD");
            item.setTimeCreated(LocalDateTime.now());
            item.setTimeUpdated(LocalDateTime.now());

            items.add(item);
        }

        return itemRepository.saveAll(items);
    }

    public CustomerOrder getCustomerOrder(Long id) {
        CustomerOrder order = orderRepository.findByOrderId(id).orElseThrow(() ->
                new OrderNotFoundException("Order not found: " + id));
        ;
        return order;
    }

    public CustomerOrder updateOrder(CustomerOrder order, OrderStatus orderStatus)
    {
        order.setStatus(orderStatus);
        order.setTimeUpdated(LocalDateTime.now());
        return orderRepository.save(order);
    }

    public Page<CustomerOrder> getCustomerOrders(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable);
    }

    public Page<CustomerOrder> getCustomerOrders(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }


}
