package com.tejait.order_service;


public class OrderResponse {

    private Long userId;
    private Double amount;
    private String status;

    public OrderResponse(Long userId, Double amount, String status) {
        this.userId = userId;
        this.amount = amount;
        this.status = status;
    }

    public Long getUserId() { return userId; }
    public Double getAmount() { return amount; }
    public String getStatus() { return status; }
}
