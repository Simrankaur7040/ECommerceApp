-- ============================================
-- E-Commerce Shopping Cart - Database Setup
-- Run this in MySQL before starting the app
-- ============================================

CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role ENUM('CUSTOMER', 'ADMIN') DEFAULT 'CUSTOMER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Categories table
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(200)
);

-- Products table
CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    price DOUBLE NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    category_id INT,
    image_url VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Cart table
CREATE TABLE IF NOT EXISTS cart (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DOUBLE NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED') DEFAULT 'PENDING',
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Order items table
CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    price DOUBLE NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Insert sample categories
INSERT INTO categories (name, description) VALUES
('Electronics', 'Electronic gadgets and devices'),
('Clothing', 'Men and Women clothing'),
('Books', 'Fiction and Non-fiction books'),
('Home & Kitchen', 'Home appliances and kitchen items'),
('Sports', 'Sports equipment and accessories');

-- Insert sample products
INSERT INTO products (name, description, price, stock, category_id) VALUES
('Laptop', 'High performance laptop with 16GB RAM', 65000.00, 50, 1),
('Smartphone', 'Latest Android smartphone with 128GB storage', 25000.00, 100, 1),
('Wireless Earbuds', 'Bluetooth 5.0 wireless earbuds with noise cancellation', 3500.00, 200, 1),
('Power Bank', '20000mAh portable power bank', 1500.00, 150, 1),
('USB-C Cable', 'Fast charging USB-C cable 1m', 299.00, 500, 1),
('T-Shirt', 'Cotton round neck t-shirt', 499.00, 300, 2),
('Jeans', 'Slim fit blue denim jeans', 1299.00, 200, 2),
('Sneakers', 'Casual running sneakers', 2499.00, 100, 2),
('Java Programming', 'Complete guide to Java programming', 599.00, 80, 3),
('Data Structures', 'DSA with Java - Interview preparation', 499.00, 60, 3),
('Python Basics', 'Learn Python from scratch', 399.00, 70, 3),
('Blender', 'Multi-purpose kitchen blender 750W', 2999.00, 40, 4),
('Water Bottle', 'Stainless steel 1L water bottle', 599.00, 200, 4),
('Cricket Bat', 'English willow cricket bat', 3999.00, 30, 5),
('Football', 'FIFA approved match football', 1499.00, 50, 5);

-- Insert admin user (password: admin123)
INSERT INTO users (username, password, full_name, email, role) VALUES
('admin', 'admin123', 'Admin User', 'admin@ecommerce.com', 'ADMIN');

-- Insert sample customer (password: test123)
INSERT INTO users (username, password, full_name, email, role) VALUES
('rahul', 'test123', 'Rahul Sharma', 'rahul@email.com', 'CUSTOMER');
