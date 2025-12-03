package com.backendguru.InventoryService.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public class OrderRejectedEvent implements Serializable {

    private String orderId;
    private String reason;
    private String rejectingService;

    public OrderRejectedEvent(String orderId, String reason, String rejectingService) {
        this.orderId = orderId;
        this.reason = reason;
        this.rejectingService = rejectingService;
    }

    public OrderRejectedEvent() {
    }

    public String getOrderId() {
        return orderId;
    }

    public String getReason() {
        return reason;
    }


    public String getRejectingService() {
        return rejectingService;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }


    public void setRejectingService(String rejectingService) {
        this.rejectingService = rejectingService;
    }
}