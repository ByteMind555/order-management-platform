package com.anz.retail.core.order.mapper;


import com.anz.retail.core.order.dao.entity.CustomerOrder;
import com.anz.retail.core.order.dao.entity.CustomerOrderItem;
import com.anz.retail.core.order.dao.entity.OrderItem;
import com.anz.retail.core.order.model.api.OrderItemResponse;
import com.anz.retail.core.order.model.api.OrderResponse;
import com.anz.retail.core.order.model.api.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderResponseMapper {

//    private OrderResponseMapper() {
//    }

    /**
     * Maps CustomerOrder to OrderResponse
     */
    public OrderResponse toOrderResponse(CustomerOrder customerOrder) {
        if (customerOrder == null) {
            return null;
        }

        List<OrderItemResponse> itemResponses = getOrderItemResponse(customerOrder);

        return new OrderResponse(
                customerOrder.getOrderId(),
                customerOrder.getCustomer().getCustomerId(),
                itemResponses,
                customerOrder.getTotalValue(),
                OrderStatus.valueOf(customerOrder.getStatus().name()),
                customerOrder.getTimeCreated(),
                customerOrder.getTimeUpdated()
        );
    }

    private static List<OrderItemResponse> getOrderItemResponse(CustomerOrder customerOrder) {

        List<OrderItemResponse> orderItemResponses = new ArrayList<>();
        List<CustomerOrderItem> orderItems = customerOrder.getOrderItems();
        for (CustomerOrderItem orderItem : orderItems) {
            OrderItem item = orderItem.getItem();
            OrderItemResponse orderItemResponse = new OrderItemResponse();
            orderItemResponse.setItemId(item.getItemId());
            orderItemResponse.setItemDescription(item.getItemDescription());
            orderItemResponse.setQuantity(orderItem.getQuantity());
            orderItemResponse.setUnitPrice(orderItem.getUnitPrice());
            orderItemResponse.setQuantity(orderItem.getQuantity());
            orderItemResponse.setTotalCost(orderItem.getTotalCost());
            orderItemResponses.add(orderItemResponse);
        }
        return orderItemResponses;
    }

}
