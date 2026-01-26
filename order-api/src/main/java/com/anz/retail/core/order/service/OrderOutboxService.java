package com.anz.retail.core.order.service;

import com.anz.retail.core.order.dao.entity.CustomerOrder;
import com.anz.retail.core.order.dao.entity.CustomerOrderEvent;
import com.anz.retail.core.order.dao.entity.CustomerOrderItem;
import com.anz.retail.core.order.dao.entity.EventStatus;
import com.anz.retail.core.order.dao.repository.CustomerOrderEventRepository;
import com.anz.retail.core.order.event.producer.payload.OrderNotificationPayload;
import com.anz.retail.core.order.model.api.OrderStatus;
import io.cloudevents.CloudEvent;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderOutboxService {

    private final CustomerOrderEventRepository eventRepository;
    private final OrderEventFactory eventFactory;
    private final OrderEventSerializer serializer;

    public OrderOutboxService(
            CustomerOrderEventRepository eventRepository,
            OrderEventFactory eventFactory,
            OrderEventSerializer serializer) {
        this.eventRepository = eventRepository;
        this.eventFactory = eventFactory;
        this.serializer = serializer;
    }

    public void createOrderEvent(
            CustomerOrder order, OrderStatus status) {

        OrderNotificationPayload payload = buildPayload(order, order.getOrderItems());
        byte[] payloadBytes = serializer.serializePayload(payload);

        CloudEvent cloudEvent =
                eventFactory.buildOrderCreatedEvent(order, order.getOrderItems(), payloadBytes);

        CustomerOrderEvent event = new CustomerOrderEvent();
        event.setAggregateType("CustomerOrder");
        event.setAggregateId(order.getOrderId());
        event.setEventType(com.anz.retail.core.order.dao.entity.OrderStatus.valueOf(status.name()));
        event.setPayload(serializer.serializeCloudEvent(cloudEvent));
        event.setStatus(EventStatus.PENDING);
        event.setTimeCreated(LocalDateTime.now());
        event.setTimeUpdated(LocalDateTime.now());

        eventRepository.save(event);
    }

    private OrderNotificationPayload buildPayload(
            CustomerOrder order, List<CustomerOrderItem> items) {

        OrderNotificationPayload payload = new OrderNotificationPayload();
        payload.setCustomerId(order.getCustomer().getCustomerId());
        payload.setCustomerName(order.getCustomer().getCustomerName());
        payload.setOrderId(order.getOrderId());
        payload.setCustomerEmail(order.getCustomer().getCustomerEmail());
        payload.setCustomerPhone(order.getCustomer().getCustomerPhone());
        payload.setNotificationPreference(order.getCustomer().getNotificationPreference());
        payload.setOrderStatus(OrderStatus.valueOf(order.getStatus().name()));

        Map<String, Integer> itemMap = new HashMap<>();
        for (CustomerOrderItem item : items) {
            itemMap.put(item.getItem().getItemDescription(), item.getQuantity());
        }

        payload.setItemDescriptionAndQuantity(itemMap);
        payload.setTotalValue(order.getTotalValue());
        payload.setCurrency(order.getCurrency());
        return payload;
    }
}
