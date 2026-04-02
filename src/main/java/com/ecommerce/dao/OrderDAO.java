package com.ecommerce.dao;

import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.CartItem;
import com.ecommerce.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderDAO — handles order database operations.
 * Demonstrates: Transactions, JDBC, Exception Handling
 */
public class OrderDAO {
    
    private ProductDAO productDAO = new ProductDAO();
    private CartDAO cartDAO = new CartDAO();
    
    /**
     * Place order — converts cart to order (uses TRANSACTION)
     * This is the most complex operation — all steps must succeed or all fail.
     */
    public Order placeOrder(int userId, List<CartItem> cartItems, double totalAmount) throws SQLException {
        Connection conn = DBConnection.getConnection();
        
        try {
            // Start transaction — all or nothing!
            conn.setAutoCommit(false);
            
            // Step 1: Create order
            String orderSql = "INSERT INTO orders (user_id, total_amount, status) VALUES (?, ?, 'CONFIRMED')";
            int orderId;
            try (PreparedStatement stmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, userId);
                stmt.setDouble(2, totalAmount);
                stmt.executeUpdate();
                
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    orderId = keys.getInt(1);
                } else {
                    throw new SQLException("Failed to get order ID");
                }
            }
            
            // Step 2: Add order items
            String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(itemSql)) {
                for (CartItem cartItem : cartItems) {
                    stmt.setInt(1, orderId);
                    stmt.setInt(2, cartItem.getProductId());
                    stmt.setInt(3, cartItem.getQuantity());
                    stmt.setDouble(4, cartItem.getProductPrice());
                    stmt.addBatch(); // Batch insert for efficiency
                }
                stmt.executeBatch();
            }
            
            // Step 3: Update product stock
            for (CartItem cartItem : cartItems) {
                if (!productDAO.updateStock(cartItem.getProductId(), cartItem.getQuantity())) {
                    throw new SQLException("Insufficient stock for product: " + cartItem.getProductName());
                }
            }
            
            // Step 4: Clear cart
            cartDAO.clearCart(userId);
            
            // All steps succeeded — commit transaction!
            conn.commit();
            
            // Return the created order
            Order order = new Order(userId, totalAmount);
            order.setId(orderId);
            order.setStatus("CONFIRMED");
            return order;
            
        } catch (SQLException e) {
            // Something failed — rollback everything!
            conn.rollback();
            throw new SQLException("Order failed: " + e.getMessage(), e);
        } finally {
            conn.setAutoCommit(true); // Restore auto-commit
        }
    }
    
    /**
     * Get all orders for a user
     */
    public List<Order> getOrdersByUser(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setUserId(rs.getInt("user_id"));
                order.setTotalAmount(rs.getDouble("total_amount"));
                order.setStatus(rs.getString("status"));
                order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
                orders.add(order);
            }
        }
        return orders;
    }
    
    /**
     * Get all orders (Admin)
     */
    public List<Order> getAllOrders() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.full_name FROM orders o JOIN users u ON o.user_id = u.id ORDER BY o.order_date DESC";
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setUserId(rs.getInt("user_id"));
                order.setTotalAmount(rs.getDouble("total_amount"));
                order.setStatus(rs.getString("status"));
                order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
                orders.add(order);
            }
        }
        return orders;
    }
    
    /**
     * Get order items for a specific order
     */
    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, p.name as product_name FROM order_items oi " +
                     "JOIN products p ON oi.product_id = p.id WHERE oi.order_id = ?";
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getInt("id"));
                item.setOrderId(rs.getInt("order_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setPrice(rs.getDouble("price"));
                items.add(item);
            }
        }
        return items;
    }
    
    /**
     * Update order status (Admin)
     */
    public boolean updateStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            return stmt.executeUpdate() > 0;
        }
    }
}
