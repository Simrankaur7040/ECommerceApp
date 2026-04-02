package com.ecommerce.ui;

import com.ecommerce.dao.*;
import com.ecommerce.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Customer Dashboard — Browse products, manage cart, place orders.
 * Demonstrates: Swing (JTable, JTabbedPane), Collections, Polymorphism
 */
public class CustomerDashboard extends JFrame {
    
    private User currentUser;
    private ProductDAO productDAO;
    private CartDAO cartDAO;
    private OrderDAO orderDAO;
    
    private JTable productTable, cartTable, orderTable;
    private DefaultTableModel productModel, cartModel, orderModel;
    private JLabel cartTotalLabel, welcomeLabel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    
    public CustomerDashboard(User user) {
        this.currentUser = user;
        this.productDAO = new ProductDAO();
        this.cartDAO = new CartDAO();
        this.orderDAO = new OrderDAO();
        initUI();
        loadProducts();
        loadCart();
        loadOrders();
    }
    
    private void initUI() {
        setTitle("E-Commerce Store - Welcome " + currentUser.getFullName());
        setSize(900, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Top panel — welcome + logout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(41, 128, 185));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        welcomeLabel = new JLabel("Welcome, " + currentUser.getFullName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(logoutBtn, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Tabbed pane — Products, Cart, Orders
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        tabbedPane.addTab("Products", createProductPanel());
        tabbedPane.addTab("My Cart", createCartPanel());
        tabbedPane.addTab("My Orders", createOrderPanel());
        
        // Refresh data when tab changes
        tabbedPane.addChangeListener(e -> {
            int index = tabbedPane.getSelectedIndex();
            if (index == 1) loadCart();
            else if (index == 2) loadOrders();
        });
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    // ==================== PRODUCTS TAB ====================
    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Search and filter bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        searchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> searchProducts());
        
        categoryFilter = new JComboBox<>(new String[]{"All Categories"});
        loadCategories();
        categoryFilter.addActionListener(e -> filterByCategory());
        
        JButton refreshBtn = new JButton("Show All");
        refreshBtn.addActionListener(e -> loadProducts());
        
        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(searchBtn);
        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryFilter);
        filterPanel.add(refreshBtn);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        // Product table
        String[] columns = {"ID", "Name", "Category", "Price (₹)", "Stock", "Description"};
        productModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        productTable = new JTable(productModel);
        productTable.setFont(new Font("Arial", Font.PLAIN, 13));
        productTable.setRowHeight(25);
        productTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(60);
        
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        
        // Add to cart button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.setBackground(new Color(39, 174, 96));
        addToCartBtn.setForeground(Color.WHITE);
        addToCartBtn.setFont(new Font("Arial", Font.BOLD, 13));
        addToCartBtn.addActionListener(e -> addToCart());
        btnPanel.add(addToCartBtn);
        
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // ==================== CART TAB ====================
    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Cart table
        String[] columns = {"ID", "Product", "Price (₹)", "Quantity", "Subtotal (₹)"};
        cartModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 13));
        cartTable.setRowHeight(25);
        
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        
        // Bottom — total + buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        cartTotalLabel = new JLabel("Total: ₹0.00");
        cartTotalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        cartTotalLabel.setForeground(new Color(39, 174, 96));
        bottomPanel.add(cartTotalLabel, BorderLayout.WEST);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton updateQtyBtn = new JButton("Update Qty");
        updateQtyBtn.addActionListener(e -> updateCartQuantity());
        
        JButton removeBtn = new JButton("Remove");
        removeBtn.setBackground(new Color(192, 57, 43));
        removeBtn.setForeground(Color.WHITE);
        removeBtn.addActionListener(e -> removeFromCart());
        
        JButton clearBtn = new JButton("Clear Cart");
        clearBtn.addActionListener(e -> clearCart());
        
        JButton checkoutBtn = new JButton("Checkout");
        checkoutBtn.setBackground(new Color(39, 174, 96));
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        checkoutBtn.addActionListener(e -> checkout());
        
        btnPanel.add(updateQtyBtn);
        btnPanel.add(removeBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(checkoutBtn);
        bottomPanel.add(btnPanel, BorderLayout.EAST);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // ==================== ORDERS TAB ====================
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"Order ID", "Total (₹)", "Status", "Date"};
        orderModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        orderTable = new JTable(orderModel);
        orderTable.setFont(new Font("Arial", Font.PLAIN, 13));
        orderTable.setRowHeight(25);
        
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton viewDetailsBtn = new JButton("View Details");
        viewDetailsBtn.addActionListener(e -> viewOrderDetails());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadOrders());
        btnPanel.add(viewDetailsBtn);
        btnPanel.add(refreshBtn);
        
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // ==================== DATA LOADING ====================
    private void loadProducts() {
        try {
            productModel.setRowCount(0);
            List<Product> products = productDAO.getAllProducts();
            for (Product p : products) {
                productModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategoryName(),
                    String.format("%.2f", p.getPrice()), p.getStock(), p.getDescription()
                });
            }
        } catch (SQLException e) {
            showError("Failed to load products: " + e.getMessage());
        }
    }
    
    private void loadCart() {
        try {
            cartModel.setRowCount(0);
            List<CartItem> items = cartDAO.getCartItems(currentUser.getId());
            for (CartItem item : items) {
                cartModel.addRow(new Object[]{
                    item.getId(), item.getProductName(),
                    String.format("%.2f", item.getProductPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getSubtotal())
                });
            }
            double total = cartDAO.getCartTotal(currentUser.getId());
            cartTotalLabel.setText(String.format("Total: ₹%.2f", total));
        } catch (SQLException e) {
            showError("Failed to load cart: " + e.getMessage());
        }
    }
    
    private void loadOrders() {
        try {
            orderModel.setRowCount(0);
            List<Order> orders = orderDAO.getOrdersByUser(currentUser.getId());
            for (Order order : orders) {
                orderModel.addRow(new Object[]{
                    order.getId(),
                    String.format("%.2f", order.getTotalAmount()),
                    order.getStatus(),
                    order.getOrderDate().toString()
                });
            }
        } catch (SQLException e) {
            showError("Failed to load orders: " + e.getMessage());
        }
    }
    
    private void loadCategories() {
        try {
            List<Category> categories = productDAO.getAllCategories();
            for (Category cat : categories) {
                categoryFilter.addItem(cat.getName());
            }
        } catch (SQLException e) {
            showError("Failed to load categories: " + e.getMessage());
        }
    }
    
    // ==================== ACTIONS ====================
    private void searchProducts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadProducts();
            return;
        }
        try {
            productModel.setRowCount(0);
            List<Product> products = productDAO.searchByName(keyword);
            for (Product p : products) {
                productModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategoryName(),
                    String.format("%.2f", p.getPrice()), p.getStock(), p.getDescription()
                });
            }
        } catch (SQLException e) {
            showError("Search failed: " + e.getMessage());
        }
    }
    
    private void filterByCategory() {
        int index = categoryFilter.getSelectedIndex();
        if (index == 0) {
            loadProducts();
            return;
        }
        try {
            List<Category> categories = productDAO.getAllCategories();
            if (index - 1 < categories.size()) {
                int categoryId = categories.get(index - 1).getId();
                productModel.setRowCount(0);
                List<Product> products = productDAO.getByCategory(categoryId);
                for (Product p : products) {
                    productModel.addRow(new Object[]{
                        p.getId(), p.getName(), p.getCategoryName(),
                        String.format("%.2f", p.getPrice()), p.getStock(), p.getDescription()
                    });
                }
            }
        } catch (SQLException e) {
            showError("Filter failed: " + e.getMessage());
        }
    }
    
    private void addToCart() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a product!");
            return;
        }
        
        int productId = (int) productModel.getValueAt(row, 0);
        int stock = (int) productModel.getValueAt(row, 4);
        
        if (stock <= 0) {
            showError("Product is out of stock!");
            return;
        }
        
        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity:", "1");
        if (qtyStr == null) return;
        
        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0 || qty > stock) {
                showError("Invalid quantity! Available stock: " + stock);
                return;
            }
            
            cartDAO.addToCart(currentUser.getId(), productId, qty);
            JOptionPane.showMessageDialog(this, "Added to cart!");
            loadCart();
        } catch (NumberFormatException e) {
            showError("Please enter a valid number!");
        } catch (SQLException e) {
            showError("Failed to add to cart: " + e.getMessage());
        }
    }
    
    private void updateCartQuantity() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a cart item!");
            return;
        }
        
        int cartId = (int) cartModel.getValueAt(row, 0);
        String qtyStr = JOptionPane.showInputDialog(this, "Enter new quantity:");
        if (qtyStr == null) return;
        
        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                showError("Quantity must be at least 1!");
                return;
            }
            cartDAO.updateQuantity(cartId, qty);
            loadCart();
        } catch (NumberFormatException e) {
            showError("Please enter a valid number!");
        } catch (SQLException e) {
            showError("Failed to update: " + e.getMessage());
        }
    }
    
    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a cart item!");
            return;
        }
        
        int cartId = (int) cartModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Remove this item from cart?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                cartDAO.removeFromCart(cartId);
                loadCart();
            } catch (SQLException e) {
                showError("Failed to remove: " + e.getMessage());
            }
        }
    }
    
    private void clearCart() {
        int confirm = JOptionPane.showConfirmDialog(this, "Clear entire cart?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                cartDAO.clearCart(currentUser.getId());
                loadCart();
            } catch (SQLException e) {
                showError("Failed to clear cart: " + e.getMessage());
            }
        }
    }
    
    private void checkout() {
        try {
            List<CartItem> items = cartDAO.getCartItems(currentUser.getId());
            if (items.isEmpty()) {
                showError("Your cart is empty!");
                return;
            }
            
            double total = cartDAO.getCartTotal(currentUser.getId());
            
            // Show order summary
            StringBuilder summary = new StringBuilder("Order Summary:\n\n");
            for (CartItem item : items) {
                summary.append(String.format("%s x%d = ₹%.2f\n", 
                    item.getProductName(), item.getQuantity(), item.getSubtotal()));
            }
            summary.append(String.format("\nTotal: ₹%.2f\n\nConfirm order?", total));
            
            int confirm = JOptionPane.showConfirmDialog(this, summary.toString(), "Checkout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Order order = orderDAO.placeOrder(currentUser.getId(), items, total);
                JOptionPane.showMessageDialog(this, 
                    "Order placed successfully!\nOrder ID: " + order.getId() + "\nTotal: ₹" + String.format("%.2f", total),
                    "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);
                loadCart();
                loadProducts();
                loadOrders();
            }
        } catch (SQLException e) {
            showError("Checkout failed: " + e.getMessage());
        }
    }
    
    private void viewOrderDetails() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            showError("Please select an order!");
            return;
        }
        
        int orderId = (int) orderModel.getValueAt(row, 0);
        try {
            List<OrderItem> items = orderDAO.getOrderItems(orderId);
            StringBuilder details = new StringBuilder("Order #" + orderId + " Details:\n\n");
            for (OrderItem item : items) {
                details.append(String.format("%s x%d @ ₹%.2f = ₹%.2f\n",
                    item.getProductName(), item.getQuantity(), item.getPrice(), item.getSubtotal()));
            }
            details.append("\nTotal: ₹" + orderModel.getValueAt(row, 1));
            details.append("\nStatus: " + orderModel.getValueAt(row, 2));
            
            JOptionPane.showMessageDialog(this, details.toString(), "Order Details", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            showError("Failed to load order details: " + e.getMessage());
        }
    }
    
    private void logout() {
        dispose();
        new LoginScreen().setVisible(true);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
