
package com.placement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AdminDashboardGUI extends JFrame {

    private JPanel contentPanel;

    private final Color darkBlue = new Color(15, 23, 42);

    private final Color sidebarColor = new Color(30, 41, 59);

    private final Color purple = new Color(124, 58, 237);

    public AdminDashboardGUI() {

        setTitle("Admin Dashboard");

        setSize(1100, 700);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Header Panel

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("ADMIN DASHBOARD");

        title.setFont(new Font("Arial", Font.BOLD, 25));

        title.setForeground(Color.WHITE);

        JLabel welcome = new JLabel("Welcome, Admin");

        welcome.setFont(new Font("Arial", Font.PLAIN, 16));

        welcome.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);

        header.add(welcome, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Sidebar Panel

        JPanel sidebar = new JPanel();

        sidebar.setBackground(sidebarColor);

        sidebar.setPreferredSize(new Dimension(230, 0));

        sidebar.setLayout(new GridLayout(6, 1, 0, 15));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 25, 15));

        JButton dashboardButton =
                createButton("Dashboard", purple);

        JButton studentsButton =
                createButton("Manage Students", purple);

        JButton companiesButton =
                createButton("Manage Companies", purple);

        JButton jobsButton =
                createButton("Manage Jobs", purple);

        JButton applicationsButton =
                createButton("Applications", purple);

        JButton logoutButton =
                createButton("Logout", new Color(220, 38, 38));

        sidebar.add(dashboardButton);
        sidebar.add(studentsButton);
        sidebar.add(companiesButton);
        sidebar.add(jobsButton);
        sidebar.add(applicationsButton);
        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);

        // Main Content Panel

        contentPanel = new JPanel(new BorderLayout(15, 20));

        contentPanel.setBackground(new Color(241, 245, 249));

        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(contentPanel, BorderLayout.CENTER);

        // Button Actions

        dashboardButton.addActionListener(
                e -> showDashboard());

        studentsButton.addActionListener(e -> {

            new StudentManagementGUI().setVisible(true);

            dispose();
        });

        companiesButton.addActionListener(e -> {

            new CompanyManagementGUI().setVisible(true);

            dispose();
        });

        jobsButton.addActionListener(e -> {

            new JobManagementGUI().setVisible(true);

            dispose();
        });

        applicationsButton.addActionListener(e -> {

            new ApplicationManagementGUI().setVisible(true);

            dispose();
        });

        logoutButton.addActionListener(e -> logout());

        // Display Dashboard by Default

        showDashboard();
    }

    // Common Button Design

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 15));

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Display Dashboard Statistics

    private void showDashboard() {

        contentPanel.removeAll();

        JLabel heading = new JLabel("Placement Overview");

        heading.setFont(new Font("Arial", Font.BOLD, 26));

        heading.setForeground(darkBlue);

        contentPanel.add(heading, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel();

        cardsPanel.setLayout(new GridLayout(2, 3, 20, 20));

        cardsPanel.setOpaque(false);

        // Retrieve Counts from MySQL

        String students = getCount(
                "SELECT COUNT(*) FROM students");

        String companies = getCount(
                "SELECT COUNT(*) FROM companies");

        String jobs = getCount(
                "SELECT COUNT(*) FROM jobs");

        String applications = getCount(
                "SELECT COUNT(*) FROM applications");

        String selected = getCount(
                "SELECT COUNT(*) FROM applications "
                + "WHERE status = 'Selected'");

        String pending = getCount(
                "SELECT COUNT(*) FROM applications "
                + "WHERE status = 'Pending'");

        // Statistics Cards

        cardsPanel.add(createCard(
                "Total Students", students,
                new Color(37, 99, 235)));

        cardsPanel.add(createCard(
                "Total Companies", companies,
                new Color(124, 58, 237)));

        cardsPanel.add(createCard(
                "Total Jobs", jobs,
                new Color(5, 150, 105)));

        cardsPanel.add(createCard(
                "Total Applications", applications,
                new Color(217, 119, 6)));

        cardsPanel.add(createCard(
                "Selected Applications", selected,
                new Color(22, 163, 74)));

        cardsPanel.add(createCard(
                "Pending Applications", pending,
                new Color(100, 116, 139)));

        contentPanel.add(cardsPanel, BorderLayout.CENTER);

        // Refresh Button

        JButton refreshButton =
                createButton("Refresh Dashboard", purple);

        refreshButton.setPreferredSize(
                new Dimension(200, 40));

        refreshButton.addActionListener(
                e -> showDashboard());

        JPanel bottomPanel = new JPanel(new FlowLayout(
                FlowLayout.RIGHT));

        bottomPanel.setOpaque(false);

        bottomPanel.add(refreshButton);

        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        contentPanel.revalidate();

        contentPanel.repaint();
    }

    // Create Statistics Card

    private JPanel createCard(
            String title, String count, Color color) {

        JPanel card = new JPanel();

        card.setLayout(new GridLayout(2, 1));

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(

                        BorderFactory.createMatteBorder(
                                5, 0, 0, 0, color),

                        BorderFactory.createEmptyBorder(
                                20, 10, 20, 10)
                ));

        JLabel countLabel = new JLabel(count);

        countLabel.setFont(
                new Font("Arial", Font.BOLD, 42));

        countLabel.setForeground(color);

        countLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 15));

        titleLabel.setForeground(darkBlue);

        titleLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        card.add(countLabel);

        card.add(titleLabel);

        return card;
    }

    // Get Count from MySQL

    private String getCount(String sql) {

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps = con.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return String.valueOf(rs.getInt(1));
            }

        } catch (SQLException e) {

            e.printStackTrace();

            return "Error";
        }

        return "0";
    }

    // Logout Method

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            new WelcomePage().setVisible(true);

            dispose();
        }
    }
}
