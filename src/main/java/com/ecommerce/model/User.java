package com.ecommerce.model;

import java.time.LocalDateTime;

/**
 * User model — represents a customer or admin.
 * Demonstrates: Encapsulation (private fields + getters/setters)
 */
public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String role; // CUSTOMER or ADMIN
    private LocalDateTime createdAt;
    
    // Default constructor
    public User() {}
    
    // Parameterized constructor
    public User(String username, String password, String fullName, String email) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = "CUSTOMER";
    }
    
    // Full constructor
    public User(int id, String username, String password, String fullName, String email, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }
    
    // Getters and Setters — Encapsulation
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
    
    @Override
    public String toString() {
        return fullName + " (" + username + ") - " + role;
    }
}
