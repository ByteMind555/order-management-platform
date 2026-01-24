package com.anz.retail.core.order.state;

import com.anz.retail.core.order.model.api.OrderStatus;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
public class OrderStatusTransitionValidator {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(
                OrderStatus.CREATED,
                EnumSet.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED)
        );

        ALLOWED_TRANSITIONS.put(
                OrderStatus.COMPLETED,
                EnumSet.noneOf(OrderStatus.class)
        );

        ALLOWED_TRANSITIONS.put(
                OrderStatus.CANCELLED,
                EnumSet.noneOf(OrderStatus.class)
        );
    }

    public void validate(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == newStatus) {
            return;
        }

        Set<OrderStatus> allowedNextStatuses =
                ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(OrderStatus.class));

        if (!allowedNextStatuses.contains(newStatus)) {
            throw new IllegalStateException(
                    String.format(
                            "Invalid status transition from %s to %s",
                            currentStatus,
                            newStatus
                    )
            );
        }
    }
}
