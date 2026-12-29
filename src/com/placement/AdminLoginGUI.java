
package com.placement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Arrays;

public class AdminLoginGUI extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginButton, backButton;
    JCheckBox showPassword;

    public AdminLoginGUI() {

        setTitle("Admin Login");
        setSize(550, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        getContentPane().setBackground(
                new Color(15, 23, 42));

        // Heading

        JLabel title = new JLabel("ADMIN LOGIN");

        title.setFont(
                new Font("Arial", Font.BOLD, 30));

        title.setForeground(Color.WHITE);

        title.setHorizontalAlignment(
                SwingConstants.CENTER);

        title.setBounds(0, 30, 550, 45);

        add(title);

        // Description

        JLabel description = new JLabel(
                "Login to manage the placement system");

        description.setForeground(
                new Color(148, 163, 184));

        description.setHorizontalAlignment(
                SwingConstants.CENTER);

        description.setBounds(0, 80, 550, 30);

        add(description);

        // Username Label

        JLabel usernameLabel = new JLabel("Username");

        usernameLabel.setForeground(Color.WHITE);

        usernameLabel.setFont(
                new Font("Arial", Font.BOLD, 15));

        usernameLabel.setBounds(100, 130, 350, 25);

        add(usernameLabel);

        // Username Field

        usernameField = new JTextField();

        usernameField.setFont(
                new Font("Arial", Font.PLAIN, 16));

        usernameField.setBounds(100, 160, 350, 40);

        add(usernameField);

        // Password Label

        JLabel passwordLabel = new JLabel("Password");

        passwordLabel.setForeground(Color.WHITE);

        passwordLabel.setFont(
                new Font("Arial", Font.BOLD, 15));

        passwordLabel.setBounds(100, 215, 350, 25);

        add(passwordLabel);

        // Password Field

        passwordField = new JPasswordField();

        passwordField.setFont(
                new Font("Arial", Font.PLAIN, 16));

        passwordField.setBounds(100, 245, 350, 40);

        add(passwordField);

        // Show Password Checkbox

        showPassword = new JCheckBox("Show Password");

        showPassword.setForeground(Color.WHITE);

        showPassword.setOpaque(false);

        showPassword.setFocusPainted(false);

        showPassword.setBounds(100, 290, 200, 30);

        add(showPassword);

        char defaultEcho = passwordField.getEchoChar();

        showPassword.addActionListener(e -> {

            if (showPassword.isSelected()) {

                passwordField.setEchoChar((char) 0);

            } else {

                passwordField.setEchoChar(defaultEcho);
            }
        });

        // Login Button

        loginButton = createButton(
                "Login", new Color(124, 58, 237));

        loginButton.setBounds(100, 335, 350, 45);

        add(loginButton);

        // Back Button

        backButton = createButton(
                "Back to Home", new Color(71, 85, 105));

        backButton.setBounds(100, 395, 350, 40);

        add(backButton);

        // Button Actions

        loginButton.addActionListener(e -> loginAdmin());

        backButton.addActionListener(e -> {

            new WelcomePage().setVisible(true);

            dispose();
        });

        getRootPane().setDefaultButton(loginButton);
    }

    // Common Button Design

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 16));

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Admin Login Method

    private void loginAdmin() {

        String username = usernameField.getText().trim();

        char[] passwordChars = passwordField.getPassword();

        String password = new String(passwordChars);

        Arrays.fill(passwordChars, '\0');

        // Empty Field Validation

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password!",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        String sql = "SELECT admin_id, username, password "
                + "FROM admin WHERE username = ?";

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() && StudentLogin.verifyPassword(
                        password, rs.getString("password"))) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Login Successful!\nWelcome Admin",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    passwordField.setText("");

                    new AdminDashboardGUI().setVisible(true);

                    dispose();

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Invalid Username or Password!",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login could not be completed.\n"
                            + "Check the database connection.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

            e.printStackTrace();
        }
    }
}
