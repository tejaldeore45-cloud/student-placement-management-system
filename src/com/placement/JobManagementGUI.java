
package com.placement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class JobManagementGUI extends JFrame {

    private JComboBox<CompanyItem> companyBox;

    private JTextField roleField;
    private JTextField packageField;
    private JTextField cgpaField;

    private JTable jobTable;
    private DefaultTableModel model;

    private int selectedJobId = -1;

    private final Color darkBlue = new Color(15, 23, 42);
    private final Color purple = new Color(124, 58, 237);

    public JobManagementGUI() {

        setTitle("Job Management");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("MANAGE JOBS");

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
                new GridLayout(4, 2, 15, 12));

        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));

        companyBox = new JComboBox<>();

        roleField = new JTextField();

        packageField = new JTextField();

        cgpaField = new JTextField();

        formPanel.add(new JLabel("Select Company:"));
        formPanel.add(companyBox);

        formPanel.add(new JLabel("Job Role:"));
        formPanel.add(roleField);

        formPanel.add(new JLabel("Package (LPA):"));
        formPanel.add(packageField);

        formPanel.add(new JLabel("Minimum CGPA:"));
        formPanel.add(cgpaField);

        // Form Buttons

        JPanel formButtons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10));

        formButtons.setBackground(Color.WHITE);

        JButton addButton = createButton(
                "Add Job", new Color(5, 150, 105));

        JButton updateButton = createButton(
                "Update Job", new Color(37, 99, 235));

        JButton clearButton = createButton(
                "Clear", new Color(71, 85, 105));

        formButtons.add(addButton);
        formButtons.add(updateButton);
        formButtons.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(formPanel, BorderLayout.CENTER);

        topPanel.add(formButtons, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Job Table

        String[] columns = {
                "Job ID",
                "Company ID",
                "Company Name",
                "Job Role",
                "Package (LPA)",
                "Minimum CGPA"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };

        jobTable = new JTable(model);

        jobTable.setFont(
                new Font("Arial", Font.PLAIN, 14));

        jobTable.setRowHeight(35);

        jobTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        jobTable.setAutoCreateRowSorter(true);

        jobTable.setFillsViewportHeight(true);

        jobTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        jobTable.getTableHeader().setBackground(darkBlue);

        jobTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(jobTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Buttons

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10));

        bottomPanel.setOpaque(false);

        JButton deleteButton = createButton(
                "Delete Job", new Color(220, 38, 38));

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

        addButton.addActionListener(e -> saveJob(false));

        updateButton.addActionListener(e -> saveJob(true));

        deleteButton.addActionListener(e -> deleteJob());

        clearButton.addActionListener(e -> clearFields());

        refreshButton.addActionListener(e -> {

            loadCompanies();

            loadJobs();
        });

        backButton.addActionListener(e -> {

            new AdminDashboardGUI().setVisible(true);

            dispose();
        });

        // Table Row Selection

        jobTable.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                selectJob();
            }
        });

        // Load Database Records

        loadCompanies();

        loadJobs();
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

    // Company Item Class

    private static class CompanyItem {

        int id;
        String name;

        CompanyItem(int id, String name) {

            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {

            return id + " - " + name;
        }
    }

    // Load Companies into JComboBox

    private void loadCompanies() {

        companyBox.removeAllItems();

        companyBox.addItem(
                new CompanyItem(-1, "Select Company"));

        String sql = "SELECT company_id, company_name "
                + "FROM companies ORDER BY company_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                companyBox.addItem(new CompanyItem(

                        rs.getInt("company_id"),

                        rs.getString("company_name")
                ));
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // 1. View All Jobs

    private void loadJobs() {

        clearFields();

        model.setRowCount(0);

        String sql = "SELECT j.job_id, j.company_id, "
                + "c.company_name, j.job_role, "
                + "j.`package`, j.eligibility_cgpa "
                + "FROM jobs j "
                + "INNER JOIN companies c "
                + "ON j.company_id = c.company_id "
                + "ORDER BY j.job_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("job_id"),

                        rs.getInt("company_id"),

                        rs.getString("company_name"),

                        rs.getString("job_role"),

                        rs.getBigDecimal("package"),

                        rs.getBigDecimal("eligibility_cgpa")
                });
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // 2 and 3. Add Job / Update Job

    private void saveJob(boolean update) {

        if (update && selectedJobId == -1) {

            showError("Please select a job first!");
            return;
        }

        CompanyItem company =
                (CompanyItem) companyBox.getSelectedItem();

        String role = roleField.getText().trim();

        String packageText = packageField.getText().trim();

        String cgpaText = cgpaField.getText().trim();

        // Empty Field Validation

        if (company == null || company.id == -1
                || role.isEmpty()
                || packageText.isEmpty()
                || cgpaText.isEmpty()) {

            showError("Please fill all fields!");
            return;
        }

        if (role.length() > 100) {

            showError("Job role cannot exceed 100 characters!");
            return;
        }

        BigDecimal salary;
        BigDecimal cgpa;

        // Numeric Validation

        try {

            salary = new BigDecimal(packageText);

            cgpa = new BigDecimal(cgpaText);

            if (salary.compareTo(BigDecimal.ZERO) <= 0
                    || salary.compareTo(
                    new BigDecimal("99999999.99")) > 0) {

                showError("Enter a valid positive salary package!");
                return;
            }

            if (cgpa.compareTo(BigDecimal.ZERO) < 0
                    || cgpa.compareTo(
                    new BigDecimal("10")) > 0) {

                showError("CGPA must be between 0 and 10!");
                return;
            }

            if (salary.scale() > 2 || cgpa.scale() > 2) {

                showError(
                        "Maximum two decimal places are allowed!");

                return;
            }

        } catch (NumberFormatException e) {

            showError("Enter valid numeric values!");
            return;
        }

        String sql;

        if (update) {

            sql = "UPDATE jobs SET company_id = ?, "
                    + "job_role = ?, `package` = ?, "
                    + "eligibility_cgpa = ? "
                    + "WHERE job_id = ?";

        } else {

            sql = "INSERT INTO jobs "
                    + "(company_id, job_role, `package`, "
                    + "eligibility_cgpa) VALUES (?, ?, ?, ?)";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, company.id);

            ps.setString(2, role);

            ps.setBigDecimal(3, salary);

            ps.setBigDecimal(4, cgpa);

            if (update) {

                ps.setInt(5, selectedJobId);
            }

            int rows = ps.executeUpdate();

            if (rows > 0) {

                if (update) {

                    JOptionPane.showMessageDialog(
                            this, "Job Updated Successfully!");

                } else {

                    JOptionPane.showMessageDialog(
                            this, "Job Added Successfully!");
                }

                loadJobs();

            } else {

                showError("No job record was changed.");
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Select Job from JTable

    private void selectJob() {

        int selectedRow = jobTable.getSelectedRow();

        if (selectedRow == -1) {

            selectedJobId = -1;

            return;
        }

        int row = jobTable.convertRowIndexToModel(
                selectedRow);

        selectedJobId = Integer.parseInt(
                model.getValueAt(row, 0).toString());

        int companyId = Integer.parseInt(
                model.getValueAt(row, 1).toString());

        companyBox.setSelectedIndex(0);

        // Select Matching Company

        for (int i = 0; i < companyBox.getItemCount(); i++) {

            CompanyItem item = companyBox.getItemAt(i);

            if (item.id == companyId) {

                companyBox.setSelectedIndex(i);

                break;
            }
        }

        roleField.setText(getCellText(row, 3));

        packageField.setText(getCellText(row, 4));

        cgpaField.setText(getCellText(row, 5));
    }

    // 4. Delete Job

    private void deleteJob() {

        if (selectedJobId == -1) {

            showError("Please select a job first!");

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Job ID "
                        + selectedJobId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        String sql = "DELETE FROM jobs WHERE job_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedJobId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this, "Job Deleted Successfully!");

                loadJobs();

            } else {

                showError("Job Not Found!");
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {

                showError(
                        "Cannot delete this job because "
                        + "students have already applied for it!");

            } else {

                showError(e.getMessage());
            }
        }
    }

    // Read Table Cell Safely

    private String getCellText(int row, int column) {

        Object value = model.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    // Clear Input Fields

    private void clearFields() {

        jobTable.clearSelection();

        selectedJobId = -1;

        if (companyBox.getItemCount() > 0) {

            companyBox.setSelectedIndex(0);
        }

        roleField.setText("");

        packageField.setText("");

        cgpaField.setText("");

        roleField.requestFocus();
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
