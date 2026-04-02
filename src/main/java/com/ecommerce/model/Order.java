package com.ecommerce.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order model — represents a completed purchase.
 */
public class Order {
    private int id;
    private int userId;
    private double totalAmount;
    private String status; // PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    private LocalDateTime orderDate;
    private List<OrderItem> items;
    
    public Order() {
        this.items = new ArrayList<>();
        this.status = "PENDING";
    }
    
    public Order(int userId, double totalAmount) {
        this();
        this.userId = userId;
        this.totalAmount = totalAmount;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    
    public void addItem(OrderItem item) {
        items.add(item);
    }
    
    @Override
    public String toString() {
        return String.format("Order #%d | Total: ₹%.2f | Status: %s | Date: %s",
                id, totalAmount, status, orderDate);
    }
}
