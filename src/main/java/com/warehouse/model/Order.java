package com.warehouse.model;

import java.time.LocalDateTime;

public class Order {
    private int id;
    private int partId;
    private String customerName;
    private String status;
    private LocalDateTime createdAt;

    public Order() {}

    public Order(int partId, String customerName, String status) {
        this.partId = partId;
        this.customerName = customerName;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPartId() { return partId; }
    public void setPartId(int partId) { this.partId = partId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("Order #%d | Customer: %s | Status: %s | Part ID: %d",
                id, customerName, status, partId);
    }
}