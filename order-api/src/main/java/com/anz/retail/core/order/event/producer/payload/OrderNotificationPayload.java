package com.anz.retail.core.order.event.producer.payload;

import com.anz.retail.core.order.model.api.OrderStatus;

import java.math.BigDecimal;
import java.util.Map;

public class OrderNotificationPayload {

    private Long customerId;
    private String customerName;
    private Long orderId;
    private String customerEmail;
    private String customerPhone;
    private String notificationPreference;
    private OrderStatus orderStatus;
    private Map<String, Integer> itemDescriptionAndQuantity;
    private BigDecimal totalValue;
    private String currency;

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getNotificationPreference() {
        return notificationPreference;
    }

    public void setNotificationPreference(String notificationPreference) {
        this.notificationPreference = notificationPreference;
    }

    public Map<String, Integer> getItemDescriptionAndQuantity() {
        return itemDescriptionAndQuantity;
    }

    public void setItemDescriptionAndQuantity(Map<String, Integer> itemDescriptionAndQuantity) {
        this.itemDescriptionAndQuantity = itemDescriptionAndQuantity;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
