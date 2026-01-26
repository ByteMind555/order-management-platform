package com.anz.retail.core.order.validation;

import com.anz.retail.core.order.exception.RequestValidationException;
import com.anz.retail.core.order.model.api.OrderCreateRequest;
import com.anz.retail.core.order.model.api.OrderItemRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderRequestValidator {

    public void validate(OrderCreateRequest request) {

        if (request == null) {
            throw new RequestValidationException("Order request must not be null.");
        }

        validateCustomerId(request.getCustomerId());
        validateItems(request.getItems());
    }

    private void validateCustomerId(Long customerId) {
        if (customerId == null || customerId <= 0) {
            throw new RequestValidationException("CustomerId: "+customerId+" must be a positive number.");
        }
    }

    private void validateItems(List<OrderItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new RequestValidationException("At least one order item is required.");
        }
    }
}
