
package com.placement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;

public class ApplicationManagementGUI extends JFrame {

    private JTable applicationTable;

    private DefaultTableModel model;

    private JTextField searchField;

    private JComboBox<String> filterBox;
    private JComboBox<String> statusBox;

    private JLabel selectedIdLabel;

    private int selectedApplicationId = -1;

    private final Color darkBlue = new Color(15, 23, 42);
    private final Color purple = new Color(124, 58, 237);

    public ApplicationManagementGUI() {

        setTitle("Application Management");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("MANAGE APPLICATIONS");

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

        // Search Panel

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10));

        searchPanel.setOpaque(false);

        searchField = new JTextField(22);

        searchField.setPreferredSize(
                new Dimension(250, 35));

        String[] filters = {
                "All Status",
                "Pending",
                "Shortlisted",
                "Selected",
                "Rejected"
        };

        filterBox = new JComboBox<>(filters);

        filterBox.setPreferredSize(
                new Dimension(140, 35));

        JButton searchButton =
                createButton("Search", purple);

        JButton refreshButton =
                createButton("Refresh", new Color(71, 85, 105));

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);

        searchPanel.add(new JLabel("Status:"));
        searchPanel.add(filterBox);

        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // Application Table

        String[] columns = {
                "Application ID",
                "Student Name",
                "Email",
                "CGPA",
                "Company",
                "Job Role",
                "Package (LPA)",
                "Status"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };

        applicationTable = new JTable(model);

        applicationTable.setFont(
                new Font("Arial", Font.PLAIN, 14));

        applicationTable.setRowHeight(35);

        applicationTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        applicationTable.setAutoCreateRowSorter(true);

        applicationTable.setFillsViewportHeight(true);

        applicationTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        applicationTable.getTableHeader().setBackground(darkBlue);

        applicationTable.getTableHeader().setForeground(Color.WHITE);

        // Status Column Colors

        applicationTable.getColumnModel()
                .getColumn(7)
                .setCellRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column);

                String status = value == null
                        ? "" : value.toString();

                setHorizontalAlignment(SwingConstants.CENTER);

                setFont(new Font("Arial", Font.BOLD, 13));

                if (isSelected) {

                    c.setForeground(table.getSelectionForeground());

                } else {

                    switch (status) {

                        case "Selected":
                            c.setForeground(new Color(22, 163, 74));
                            break;

                        case "Pending":
                            c.setForeground(new Color(180, 83, 9));
                            break;

                        case "Shortlisted":
                            c.setForeground(new Color(37, 99, 235));
                            break;

                        case "Rejected":
                            c.setForeground(new Color(220, 38, 38));
                            break;

                        default:
                            c.setForeground(Color.BLACK);
                    }
                }

                return c;
            }
        });

        JScrollPane scrollPane =
                new JScrollPane(applicationTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Update Status Panel

        JPanel updatePanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 15));

        updatePanel.setBackground(Color.WHITE);

        selectedIdLabel = new JLabel("Selected ID: None");

        selectedIdLabel.setFont(
                new Font("Arial", Font.BOLD, 14));

        String[] statuses = {
                "Pending",
                "Shortlisted",
                "Selected",
                "Rejected"
        };

        statusBox = new JComboBox<>(statuses);

        statusBox.setPreferredSize(
                new Dimension(150, 35));

        statusBox.setEnabled(false);

        JButton updateButton = createButton(
                "Update Status", new Color(5, 150, 105));

        JButton backButton = createButton(
                "Back to Dashboard", new Color(71, 85, 105));

        updatePanel.add(selectedIdLabel);

        updatePanel.add(new JLabel("New Status:"));

        updatePanel.add(statusBox);

        updatePanel.add(updateButton);

        updatePanel.add(backButton);

        mainPanel.add(updatePanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Button Actions

        searchButton.addActionListener(
                e -> loadApplications());

        searchField.addActionListener(
                e -> loadApplications());

        filterBox.addActionListener(
                e -> loadApplications());

        refreshButton.addActionListener(e -> {

            searchField.setText("");

            if (filterBox.getSelectedIndex() != 0) {

                filterBox.setSelectedIndex(0);

            } else {

                loadApplications();
            }
        });

        updateButton.addActionListener(
                e -> updateStatus());

        backButton.addActionListener(e -> {

            new AdminDashboardGUI().setVisible(true);

            dispose();
        });

        // Table Row Selection

        applicationTable.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                selectApplication();
            }
        });

        // Load All Applications

        loadApplications();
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

    // 1. View, Search and Filter Applications

    private void loadApplications() {

        applicationTable.clearSelection();

        selectedApplicationId = -1;

        selectedIdLabel.setText("Selected ID: None");

        statusBox.setEnabled(false);

        model.setRowCount(0);

        String keyword = searchField.getText().trim();

        String filter =
                filterBox.getSelectedItem().toString();

        String sql = "SELECT a.application_id, "
                + "s.name, s.email, s.cgpa, "
                + "c.company_name, j.job_role, "
                + "j.`package`, a.status "
                + "FROM applications a "
                + "INNER JOIN students s "
                + "ON a.student_id = s.student_id "
                + "INNER JOIN jobs j "
                + "ON a.job_id = j.job_id "
                + "INNER JOIN companies c "
                + "ON j.company_id = c.company_id "
                + "WHERE (s.name LIKE ? "
                + "OR s.email LIKE ? "
                + "OR c.company_name LIKE ? "
                + "OR j.job_role LIKE ?)";

        if (!filter.equals("All Status")) {

            sql += " AND a.status = ?";
        }

        sql += " ORDER BY a.application_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, search);

            if (!filter.equals("All Status")) {

                ps.setString(5, filter);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{

                            rs.getInt("application_id"),

                            rs.getString("name"),

                            rs.getString("email"),

                            rs.getBigDecimal("cgpa"),

                            rs.getString("company_name"),

                            rs.getString("job_role"),

                            rs.getBigDecimal("package"),

                            rs.getString("status")
                    });
                }
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // 2. Select Application

    private void selectApplication() {

        int selectedRow = applicationTable.getSelectedRow();

        if (selectedRow == -1) {

            selectedApplicationId = -1;

            selectedIdLabel.setText("Selected ID: None");

            statusBox.setEnabled(false);

            return;
        }

        int row = applicationTable.convertRowIndexToModel(
                selectedRow);

        selectedApplicationId = Integer.parseInt(
                model.getValueAt(row, 0).toString());

        selectedIdLabel.setText(
                "Selected ID: " + selectedApplicationId);

        Object currentStatus = model.getValueAt(row, 7);

        statusBox.setSelectedItem(currentStatus);

        statusBox.setEnabled(true);
    }

    // 3. Update Application Status

    private void updateStatus() {

        if (selectedApplicationId == -1) {

            showError("Please select an application first!");

            return;
        }

        String status =
                statusBox.getSelectedItem().toString();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Update Application ID "
                        + selectedApplicationId
                        + " to " + status + "?",
                "Confirm Status Update",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        String sql = "UPDATE applications "
                + "SET status = ? "
                + "WHERE application_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);

            ps.setInt(2, selectedApplicationId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Application Status Updated Successfully!");

                loadApplications();

            } else {

                showError("No application record was changed.");
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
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
