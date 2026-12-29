
package com.placement;

import javax.swing.*;
import java.awt.*;

public class WelcomePage extends JFrame {

    JButton studentLogin;
    JButton studentRegister;
    JButton adminLogin;
    JButton exit;

    public WelcomePage() {

        setTitle("Student Placement Management System");

        setSize(750, 600);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setResizable(false);

        setLayout(null);

        getContentPane().setBackground(
                new Color(15, 23, 42));

        // Main Heading

        JLabel title = new JLabel(
                "STUDENT PLACEMENT");

        title.setFont(new Font(
                "Arial", Font.BOLD, 32));

        title.setForeground(Color.WHITE);

        title.setHorizontalAlignment(
                SwingConstants.CENTER);

        title.setBounds(0, 45, 750, 45);

        add(title);

        // Second Heading

        JLabel subtitle = new JLabel(
                "MANAGEMENT SYSTEM");

        subtitle.setFont(new Font(
                "Arial", Font.BOLD, 26));

        subtitle.setForeground(Color.WHITE);

        subtitle.setHorizontalAlignment(
                SwingConstants.CENTER);

        subtitle.setBounds(0, 95, 750, 40);

        add(subtitle);

        // Description

        JLabel description = new JLabel(
                "Connecting Students with Career Opportunities");

        description.setFont(new Font(
                "Arial", Font.PLAIN, 15));

        description.setForeground(
                new Color(148, 163, 184));

        description.setHorizontalAlignment(
                SwingConstants.CENTER);

        description.setBounds(0, 145, 750, 30);

        add(description);

        // Student Login Button

        studentLogin = createButton(
                "Student Login",
                new Color(37, 99, 235));

        studentLogin.setBounds(245, 205, 250, 45);

        add(studentLogin);

        // Student Registration Button

        studentRegister = createButton(
                "Student Registration",
                new Color(5, 150, 105));

        studentRegister.setBounds(245, 270, 250, 45);

        add(studentRegister);

        // Admin Login Button

        adminLogin = createButton(
                "Admin Login",
                new Color(124, 58, 237));

        adminLogin.setBounds(245, 335, 250, 45);

        add(adminLogin);

        // Exit Button

        exit = createButton(
                "Exit",
                new Color(220, 38, 38));

        exit.setBounds(245, 400, 250, 45);

        add(exit);

        // Footer

        JLabel footer = new JLabel(
                "Developed by Tejal Deore | Java & MySQL");

        footer.setFont(new Font(
                "Arial", Font.PLAIN, 13));

        footer.setForeground(
                new Color(148, 163, 184));

        footer.setHorizontalAlignment(
                SwingConstants.CENTER);

        footer.setBounds(0, 490, 750, 30);

        add(footer);

        // Button Actions

        studentLogin.addActionListener(e -> {

            new StudentLoginGUI().setVisible(true);

            dispose();

        });

        studentRegister.addActionListener(e -> {

            new StudentRegistrationGUI().setVisible(true);

            dispose();

        });

        adminLogin.addActionListener(e -> {

            new AdminLoginGUI().setVisible(true);

            dispose();

        });

        exit.addActionListener(e -> {

            System.exit(0);

        });
    }

    // Common Button Design

    private JButton createButton(
            String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font(
                "Arial", Font.BOLD, 16));

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setOpaque(true);

        button.setCursor(new Cursor(
                Cursor.HAND_CURSOR));

        return button;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new WelcomePage().setVisible(true);

        });
    }
}
