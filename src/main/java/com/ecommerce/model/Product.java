package com.ecommerce.model;

/**
 * Product model — represents an item for sale.
 * Demonstrates: Encapsulation, Comparable (for sorting)
 */
public class Product implements Comparable<Product> {
    private int id;
    private String name;
    private String description;
    private double price;
    private int stock;
    private int categoryId;
    private String categoryName;
    private String imageUrl;
    
    // Default constructor
    public Product() {}
    
    // Constructor for creating new product
    public Product(String name, String description, double price, int stock, int categoryId) {
        this.name = name;
        this.description = description;
        setPrice(price);    // Uses setter for validation
        setStock(stock);    // Uses setter for validation
        this.categoryId = categoryId;
    }
    
    // Full constructor
    public Product(int id, String name, String description, double price, int stock, int categoryId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
    }
    
    // Getters and Setters with validation — Encapsulation
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative!");
        }
        this.price = price;
    }
    
    public int getStock() { return stock; }
    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }
        this.stock = stock;
    }
    
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public boolean isInStock() {
        return stock > 0;
    }
    
    // Comparable — sort by price (ascending)
    @Override
    public int compareTo(Product other) {
        return Double.compare(this.price, other.price);
    }
    
    @Override
    public String toString() {
        return String.format("%s - ₹%.2f (Stock: %d)", name, price, stock);
    }
}
