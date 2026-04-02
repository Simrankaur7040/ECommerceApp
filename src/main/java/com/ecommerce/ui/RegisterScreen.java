package com.ecommerce.ui;

import com.ecommerce.dao.UserDAO;
import com.ecommerce.model.User;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Register Screen — New user registration.
 */
public class RegisterScreen extends JDialog {
    
    private JTextField usernameField, fullNameField, emailField;
    private JPasswordField passwordField, confirmPasswordField;
    private UserDAO userDAO;
    
    public RegisterScreen(JFrame parent) {
        super(parent, "Register New Account", true);
        userDAO = new UserDAO();
        initUI();
    }
    
    private void initUI() {
        setSize(400, 400);
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(new Color(236, 240, 241));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Title
        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);
        gbc.gridwidth = 1;
        
        // Full Name
        addFormField(panel, gbc, 1, "Full Name:", fullNameField = new JTextField(15));
        
        // Username
        addFormField(panel, gbc, 2, "Username:", usernameField = new JTextField(15));
        
        // Email
        addFormField(panel, gbc, 3, "Email:", emailField = new JTextField(15));
        
        // Password
        addFormField(panel, gbc, 4, "Password:", passwordField = new JPasswordField(15));
        
        // Confirm Password
        addFormField(panel, gbc, 5, "Confirm:", confirmPasswordField = new JPasswordField(15));
        
        // Register button
        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(39, 174, 96));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("Arial", Font.BOLD, 14));
        registerBtn.setFocusPainted(false);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        panel.add(registerBtn, gbc);
        
        registerBtn.addActionListener(e -> handleRegister());
        
        add(panel);
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(lbl, gbc);
        
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.gridy = row;
        panel.add(field, gbc);
    }
    
    private void handleRegister() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // Validation
        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Invalid email address!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            if (userDAO.usernameExists(username)) {
                JOptionPane.showMessageDialog(this, "Username already taken!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            User user = new User(username, password, fullName, email);
            if (userDAO.register(user)) {
                JOptionPane.showMessageDialog(this, "Registration successful! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
