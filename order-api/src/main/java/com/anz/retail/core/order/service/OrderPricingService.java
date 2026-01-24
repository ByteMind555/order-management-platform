package com.anz.retail.core.order.service;

import com.anz.retail.core.order.dao.entity.OrderItem;
import com.anz.retail.core.order.dao.repository.OrderItemRepository;
import com.anz.retail.core.order.model.api.OrderCreateRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class OrderPricingService {

    private final OrderItemRepository catalogRepository;

    public OrderPricingService(OrderItemRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    public BigDecimal calculateTotal(OrderCreateRequest request) {
        return request.getItems().stream()
                .map(item -> {
                    OrderItem catalogItem = catalogRepository.findById(item.getItemId())
                            .orElseThrow(() ->
                                    new IllegalArgumentException("Item not found: " + item.getItemId()));

                    return catalogItem.getCurrentPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
