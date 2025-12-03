package com.backendguru.InventoryService.dto;

import java.time.LocalDateTime;

public class InventoryCreatedEvent {

    private String orderId;

    private Long userId;

    public InventoryCreatedEvent(){

    }

    public InventoryCreatedEvent(String orderId, Long userId) {
        this.orderId = orderId;
        this.userId = userId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}