
package com.placement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CompanyManagementGUI extends JFrame {

    private JTextField companyField, locationField;

    private JTable companyTable;

    private DefaultTableModel model;

    private int selectedCompanyId = -1;

    private final Color darkBlue = new Color(15, 23, 42);

    private final Color purple = new Color(124, 58, 237);

    public CompanyManagementGUI() {

        setTitle("Company Management");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("MANAGE COMPANIES");

        title.setFont(new Font("Arial", Font.BOLD, 26));

        title.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Main Panel

        JPanel mainPanel = new JPanel(
                new BorderLayout(15, 15));

        mainPanel.setBackground(new Color(241, 245, 249));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form Panel

        JPanel formPanel = new JPanel(
                new GridLayout(2, 2, 15, 15));

        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel companyLabel = new JLabel("Company Name:");

        companyLabel.setFont(
                new Font("Arial", Font.BOLD, 15));

        companyField = new JTextField();

        companyField.setFont(
                new Font("Arial", Font.PLAIN, 15));

        JLabel locationLabel = new JLabel("Location:");

        locationLabel.setFont(
                new Font("Arial", Font.BOLD, 15));

        locationField = new JTextField();

        locationField.setFont(
                new Font("Arial", Font.PLAIN, 15));

        formPanel.add(companyLabel);
        formPanel.add(companyField);
        formPanel.add(locationLabel);
        formPanel.add(locationField);

        // Form Buttons

        JPanel formButtons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10));

        formButtons.setBackground(Color.WHITE);

        JButton addButton = createButton(
                "Add Company", new Color(5, 150, 105));

        JButton updateButton = createButton(
                "Update Company", new Color(37, 99, 235));

        JButton clearButton = createButton(
                "Clear", new Color(71, 85, 105));

        formButtons.add(addButton);
        formButtons.add(updateButton);
        formButtons.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(formPanel, BorderLayout.CENTER);

        topPanel.add(formButtons, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Company Table

        String[] columns = {
                "Company ID",
                "Company Name",
                "Location"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };

        companyTable = new JTable(model);

        companyTable.setFont(
                new Font("Arial", Font.PLAIN, 15));

        companyTable.setRowHeight(35);

        companyTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        companyTable.setAutoCreateRowSorter(true);

        companyTable.setFillsViewportHeight(true);

        companyTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 15));

        companyTable.getTableHeader().setBackground(darkBlue);

        companyTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(companyTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Buttons

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10));

        bottomPanel.setOpaque(false);

        JButton deleteButton = createButton(
                "Delete Company", new Color(220, 38, 38));

        JButton refreshButton = createButton(
                "Refresh", purple);

        JButton backButton = createButton(
                "Back to Dashboard", new Color(71, 85, 105));

        bottomPanel.add(deleteButton);
        bottomPanel.add(refreshButton);
        bottomPanel.add(backButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Button Actions

        addButton.addActionListener(e -> addCompany());

        updateButton.addActionListener(e -> updateCompany());

        deleteButton.addActionListener(e -> deleteCompany());

        clearButton.addActionListener(e -> clearFields());

        refreshButton.addActionListener(e -> loadCompanies());

        backButton.addActionListener(e -> {

            new AdminDashboardGUI().setVisible(true);

            dispose();
        });

        // Table Row Selection

        companyTable.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                selectCompany();
            }
        });

        // Display All Companies

        loadCompanies();
    }

    // Common Button Design

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setOpaque(true);

        button.setPreferredSize(new Dimension(180, 38));

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // 1. Add Company

    private void addCompany() {

        String name = companyField.getText().trim();

        String location = locationField.getText().trim();

        if (!validateFields(name, location)) {

            return;
        }

        String sql = "INSERT INTO companies "
                + "(company_name, location) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);

            ps.setString(2, location);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this, "Company Added Successfully!");

                loadCompanies();
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // 2. View All Companies

    private void loadCompanies() {

        clearFields();

        model.setRowCount(0);

        String sql = "SELECT company_id, company_name, "
                + "location FROM companies "
                + "ORDER BY company_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("company_id"),

                        rs.getString("company_name"),

                        rs.getString("location")
                });
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Select Company from JTable

    private void selectCompany() {

        int selectedRow = companyTable.getSelectedRow();

        if (selectedRow == -1) {

            selectedCompanyId = -1;

            return;
        }

        int row = companyTable.convertRowIndexToModel(
                selectedRow);

        selectedCompanyId = Integer.parseInt(
                model.getValueAt(row, 0).toString());

        companyField.setText(
                model.getValueAt(row, 1).toString());

        Object location = model.getValueAt(row, 2);

        locationField.setText(
                location == null ? "" : location.toString());
    }

    // 3. Update Company

    private void updateCompany() {

        if (selectedCompanyId == -1) {

            showError("Please select a company first!");

            return;
        }

        String name = companyField.getText().trim();

        String location = locationField.getText().trim();

        if (!validateFields(name, location)) {

            return;
        }

        String sql = "UPDATE companies "
                + "SET company_name = ?, location = ? "
                + "WHERE company_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);

            ps.setString(2, location);

            ps.setInt(3, selectedCompanyId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this, "Company Updated Successfully!");

                loadCompanies();

            } else {

                showError("Company Not Found!");
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // 4. Delete Company

    private void deleteCompany() {

        if (selectedCompanyId == -1) {

            showError("Please select a company first!");

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + "Company ID " + selectedCompanyId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        String sql = "DELETE FROM companies "
                + "WHERE company_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedCompanyId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this, "Company Deleted Successfully!");

                loadCompanies();

            } else {

                showError("Company Not Found!");
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {

                showError(
                        "Cannot delete this company because "
                        + "jobs are associated with it!");

            } else {

                showError(e.getMessage());
            }
        }
    }

    // Input Validation

    private boolean validateFields(
            String name, String location) {

        if (name.isEmpty() || location.isEmpty()) {

            showError("Please fill all fields!");

            return false;
        }

        if (name.length() > 100 || location.length() > 100) {

            showError("Maximum 100 characters are allowed!");

            return false;
        }

        return true;
    }

    // Clear Input Fields

    private void clearFields() {

        companyTable.clearSelection();

        companyField.setText("");

        locationField.setText("");

        selectedCompanyId = -1;

        companyField.requestFocus();
    }

    // Error Message

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
