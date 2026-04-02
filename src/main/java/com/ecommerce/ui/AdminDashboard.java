package com.ecommerce.ui;

import com.ecommerce.dao.*;
import com.ecommerce.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin Dashboard — Manage products, view orders, update status.
 */
public class AdminDashboard extends JFrame {
    
    private User currentUser;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    
    private JTable productTable, orderTable;
    private DefaultTableModel productModel, orderModel;
    
    public AdminDashboard(User user) {
        this.currentUser = user;
        this.productDAO = new ProductDAO();
        this.orderDAO = new OrderDAO();
        initUI();
        loadProducts();
        loadOrders();
    }
    
    private void initUI() {
        setTitle("Admin Dashboard - " + currentUser.getFullName());
        setSize(950, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(142, 68, 173));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(logoutBtn, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        tabbedPane.addTab("Manage Products", createProductPanel());
        tabbedPane.addTab("Manage Orders", createOrderPanel());
        
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) loadOrders();
        });
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    // ==================== PRODUCTS TAB ====================
    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"ID", "Name", "Category", "Price (₹)", "Stock", "Description"};
        productModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        productTable = new JTable(productModel);
        productTable.setFont(new Font("Arial", Font.PLAIN, 13));
        productTable.setRowHeight(25);
        
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        
        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton addBtn = createBtn("Add Product", new Color(39, 174, 96));
        addBtn.addActionListener(e -> addProduct());
        
        JButton editBtn = createBtn("Edit Product", new Color(41, 128, 185));
        editBtn.addActionListener(e -> editProduct());
        
        JButton deleteBtn = createBtn("Delete Product", new Color(192, 57, 43));
        deleteBtn.addActionListener(e -> deleteProduct());
        
        JButton refreshBtn = createBtn("Refresh", new Color(127, 140, 141));
        refreshBtn.addActionListener(e -> loadProducts());
        
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);
        
        panel.add(btnPanel, BorderLayout.SOUTH);
        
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
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton viewBtn = createBtn("View Details", new Color(41, 128, 185));
        viewBtn.addActionListener(e -> viewOrderDetails());
        
        JButton updateBtn = createBtn("Update Status", new Color(39, 174, 96));
        updateBtn.addActionListener(e -> updateOrderStatus());
        
        JButton refreshBtn = createBtn("Refresh", new Color(127, 140, 141));
        refreshBtn.addActionListener(e -> loadOrders());
        
        btnPanel.add(viewBtn);
        btnPanel.add(updateBtn);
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
    
    private void loadOrders() {
        try {
            orderModel.setRowCount(0);
            List<Order> orders = orderDAO.getAllOrders();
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
    
    // ==================== PRODUCT ACTIONS ====================
    private void addProduct() {
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();
        JTextField categoryField = new JTextField();
        
        Object[] fields = {
            "Name:", nameField,
            "Description:", descField,
            "Price:", priceField,
            "Stock:", stockField,
            "Category ID (1-5):", categoryField
        };
        
        int result = JOptionPane.showConfirmDialog(this, fields, "Add Product", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Product product = new Product(
                    nameField.getText().trim(),
                    descField.getText().trim(),
                    Double.parseDouble(priceField.getText().trim()),
                    Integer.parseInt(stockField.getText().trim()),
                    Integer.parseInt(categoryField.getText().trim())
                );
                
                if (productDAO.addProduct(product)) {
                    JOptionPane.showMessageDialog(this, "Product added!");
                    loadProducts();
                }
            } catch (NumberFormatException e) {
                showError("Invalid number format!");
            } catch (SQLException e) {
                showError("Failed to add product: " + e.getMessage());
            }
        }
    }
    
    private void editProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a product!");
            return;
        }
        
        int id = (int) productModel.getValueAt(row, 0);
        
        try {
            Product product = productDAO.findById(id);
            if (product == null) return;
            
            JTextField nameField = new JTextField(product.getName());
            JTextField descField = new JTextField(product.getDescription());
            JTextField priceField = new JTextField(String.valueOf(product.getPrice()));
            JTextField stockField = new JTextField(String.valueOf(product.getStock()));
            JTextField categoryField = new JTextField(String.valueOf(product.getCategoryId()));
            
            Object[] fields = {
                "Name:", nameField,
                "Description:", descField,
                "Price:", priceField,
                "Stock:", stockField,
                "Category ID:", categoryField
            };
            
            int result = JOptionPane.showConfirmDialog(this, fields, "Edit Product", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                product.setName(nameField.getText().trim());
                product.setDescription(descField.getText().trim());
                product.setPrice(Double.parseDouble(priceField.getText().trim()));
                product.setStock(Integer.parseInt(stockField.getText().trim()));
                product.setCategoryId(Integer.parseInt(categoryField.getText().trim()));
                
                if (productDAO.updateProduct(product)) {
                    JOptionPane.showMessageDialog(this, "Product updated!");
                    loadProducts();
                }
            }
        } catch (NumberFormatException e) {
            showError("Invalid number format!");
        } catch (SQLException e) {
            showError("Failed to edit product: " + e.getMessage());
        }
    }
    
    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a product!");
            return;
        }
        
        int id = (int) productModel.getValueAt(row, 0);
        String name = (String) productModel.getValueAt(row, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Delete product: " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (productDAO.deleteProduct(id)) {
                    JOptionPane.showMessageDialog(this, "Product deleted!");
                    loadProducts();
                }
            } catch (SQLException e) {
                showError("Failed to delete: " + e.getMessage());
            }
        }
    }
    
    // ==================== ORDER ACTIONS ====================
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
    
    private void updateOrderStatus() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            showError("Please select an order!");
            return;
        }
        
        int orderId = (int) orderModel.getValueAt(row, 0);
        String[] statuses = {"PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"};
        
        String newStatus = (String) JOptionPane.showInputDialog(this, "Select new status:", 
            "Update Status", JOptionPane.QUESTION_MESSAGE, null, statuses, orderModel.getValueAt(row, 2));
        
        if (newStatus != null) {
            try {
                if (orderDAO.updateStatus(orderId, newStatus)) {
                    JOptionPane.showMessageDialog(this, "Status updated to: " + newStatus);
                    loadOrders();
                }
            } catch (SQLException e) {
                showError("Failed to update status: " + e.getMessage());
            }
        }
    }
    
    private JButton createBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    private void logout() {
        dispose();
        new LoginScreen().setVisible(true);
    }
    
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
