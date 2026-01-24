package com.anz.retail.core.order.model.api;

import java.math.BigDecimal;

public class OrderItemResponse {

    private Long itemId;
    private String itemDescription;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalCost;

    // Constructors
    public OrderItemResponse() {}

    public OrderItemResponse(Long itemId, String itemDescription, int quantity, BigDecimal unitPrice, BigDecimal totalCost) {
        this.itemId = itemId;
        this.itemDescription = itemDescription;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalCost = totalCost;
    }

    // Getters and Setters
    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }
}
