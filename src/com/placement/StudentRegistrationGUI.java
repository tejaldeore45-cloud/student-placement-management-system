
package com.placement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentRegistrationGUI extends JFrame {

    JTextField nameField, emailField;
    JTextField phoneField, cgpaField;

    JPasswordField passwordField;
    JPasswordField confirmPasswordField;

    JComboBox<String> departmentBox;

    JCheckBox showPassword;

    JButton registerButton, clearButton, backButton;

    public StudentRegistrationGUI() {

        setTitle("Student Registration");
        setSize(650, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        getContentPane().setBackground(
                new Color(15, 23, 42));

        // Heading

        JLabel title = new JLabel("STUDENT REGISTRATION");

        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBounds(0, 25, 650, 40);

        add(title);

        JLabel description = new JLabel(
                "Create your placement account");

        description.setForeground(
                new Color(148, 163, 184));

        description.setHorizontalAlignment(
                SwingConstants.CENTER);

        description.setBounds(0, 65, 650, 30);

        add(description);

        // Full Name

        addLabel("Full Name", 120);

        nameField = new JTextField();
        nameField.setBounds(240, 120, 320, 35);
        add(nameField);

        // Email

        addLabel("Email Address", 175);

        emailField = new JTextField();
        emailField.setBounds(240, 175, 320, 35);
        add(emailField);

        // Password

        addLabel("Password", 230);

        passwordField = new JPasswordField();
        passwordField.setBounds(240, 230, 320, 35);
        add(passwordField);

        // Confirm Password

        addLabel("Confirm Password", 285);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(240, 285, 320, 35);
        add(confirmPasswordField);

        // Phone Number

        addLabel("Phone Number", 340);

        phoneField = new JTextField();
        phoneField.setBounds(240, 340, 320, 35);
        add(phoneField);

        // Department

        addLabel("Department", 395);

        String[] departments = {
                "Select Department",
                "Computer Engineering",
                "Information Technology",
                "Mechanical Engineering",
                "Civil Engineering",
                "Electronics and Telecommunication",
                "Artificial Intelligence and Data Science",
                "Other"
        };

        departmentBox = new JComboBox<>(departments);
        departmentBox.setBounds(240, 395, 320, 35);
        add(departmentBox);

        // CGPA

        addLabel("CGPA", 450);

        cgpaField = new JTextField();
        cgpaField.setBounds(240, 450, 320, 35);
        add(cgpaField);

        // Show Password

        showPassword = new JCheckBox("Show Password");

        showPassword.setForeground(Color.WHITE);
        showPassword.setOpaque(false);
        showPassword.setFocusPainted(false);
        showPassword.setBounds(240, 490, 200, 30);

        add(showPassword);

        char defaultEcho = passwordField.getEchoChar();
        char confirmEcho = confirmPasswordField.getEchoChar();

        showPassword.addActionListener(e -> {

            if (showPassword.isSelected()) {

                passwordField.setEchoChar((char) 0);
                confirmPasswordField.setEchoChar((char) 0);

            } else {

                passwordField.setEchoChar(defaultEcho);
                confirmPasswordField.setEchoChar(confirmEcho);
            }
        });

        // Register Button

        registerButton = createButton(
                "Register", new Color(5, 150, 105));

        registerButton.setBounds(80, 535, 480, 40);

        add(registerButton);

        // Clear Button

        clearButton = createButton(
                "Clear", new Color(71, 85, 105));

        clearButton.setBounds(80, 590, 230, 35);

        add(clearButton);

        // Back Button

        backButton = createButton(
                "Back to Home", new Color(71, 85, 105));

        backButton.setBounds(330, 590, 230, 35);

        add(backButton);

        // Button Actions

        registerButton.addActionListener(
                e -> registerStudent());

        clearButton.addActionListener(
                e -> clearFields());

        backButton.addActionListener(e -> {

            new WelcomePage().setVisible(true);

            dispose();
        });

        getRootPane().setDefaultButton(registerButton);
    }

    // Common Label Method

    private void addLabel(String text, int y) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("Arial", Font.BOLD, 15));

        label.setForeground(Color.WHITE);

        label.setBounds(80, y, 160, 35);

        add(label);
    }

    // Common Button Method

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 15));

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Registration Method

    private void registerStudent() {

        String name = nameField.getText().trim();

        String email = emailField.getText().trim();

        String password = new String(
                passwordField.getPassword());

        String confirmPassword = new String(
                confirmPasswordField.getPassword());

        String phone = phoneField.getText().trim();

        String department =
                departmentBox.getSelectedItem().toString();

        String cgpaText = cgpaField.getText().trim();

        // Empty Field Validation

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()
                || phone.isEmpty()
                || cgpaText.isEmpty()
                || departmentBox.getSelectedIndex() == 0) {

            showError("Please fill all fields!");
            return;
        }

        // Email Validation

        if (!email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            showError("Enter a valid email address!");
            return;
        }

        // Password Length Validation

        if (password.length() < 8) {

            showError(
                    "Password must contain at least 8 characters!");

            return;
        }

        // Confirm Password Validation

        if (!password.equals(confirmPassword)) {

            showError("Passwords do not match!");
            return;
        }

        // Phone Number Validation

        if (!phone.matches("[0-9]{10}")) {

            showError("Enter a valid 10-digit phone number!");
            return;
        }

        // CGPA Validation

        double cgpa;

        try {

            cgpa = Double.parseDouble(cgpaText);

            if (!Double.isFinite(cgpa)
                    || cgpa < 0 || cgpa > 10) {

                showError("CGPA must be between 0 and 10!");
                return;
            }

        } catch (NumberFormatException e) {

            showError("Enter a valid CGPA!");
            return;
        }

        // Database Query

        String sql = "INSERT INTO students "
                + "(name, email, password, phone, department, cgpa) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps = con.prepareStatement(sql)) {

            String hashedPassword =
                    StudentRegistration.hashPassword(password);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashedPassword);
            ps.setString(4, phone);
            ps.setString(5, department);
            ps.setDouble(6, cgpa);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Registration Successful!\n"
                                + "You can now login.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                new StudentLoginGUI().setVisible(true);

                dispose();
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                showError("Email is already registered!");

            } else {

                showError("Database error. Registration failed!");

                e.printStackTrace();
            }

        } catch (Exception e) {

            showError("Registration Failed!");

            e.printStackTrace();
        }
    }

    // Error Message Method

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Registration Error",
                JOptionPane.ERROR_MESSAGE);
    }

    // Clear Fields Method

    private void clearFields() {

        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        phoneField.setText("");
        cgpaField.setText("");

        departmentBox.setSelectedIndex(0);

        nameField.requestFocus();
    }
}
