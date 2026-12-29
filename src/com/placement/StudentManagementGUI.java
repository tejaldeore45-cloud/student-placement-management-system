
package com.placement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentManagementGUI extends JFrame {

    private JTable studentTable;
    private DefaultTableModel model;
    private JTextField searchField;

    private final Color darkBlue = new Color(15, 23, 42);
    private final Color purple = new Color(124, 58, 237);

    public StudentManagementGUI() {

        setTitle("Student Management");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header Panel

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("MANAGE STUDENTS");

        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Main Panel

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));

        mainPanel.setBackground(new Color(241, 245, 249));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Search Panel

        JPanel searchPanel = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 10, 5));

        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Student:");

        searchLabel.setFont(
                new Font("Arial", Font.BOLD, 14));

        searchField = new JTextField(25);

        searchField.setPreferredSize(
                new Dimension(250, 35));

        JButton searchButton =
                createButton("Search", purple);

        JButton refreshButton =
                createButton("Refresh", new Color(71, 85, 105));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // Student Table

        String[] columns = {
                "Student ID",
                "Name",
                "Email",
                "Phone",
                "Department",
                "CGPA"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };

        studentTable = new JTable(model);

        studentTable.setFont(
                new Font("Arial", Font.PLAIN, 14));

        studentTable.setRowHeight(35);

        studentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        studentTable.setAutoCreateRowSorter(true);

        studentTable.setFillsViewportHeight(true);

        studentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        studentTable.getTableHeader().setBackground(darkBlue);

        studentTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(studentTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Buttons

        JPanel buttonPanel = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 20, 10));

        buttonPanel.setOpaque(false);

        JButton updateButton = createButton(
                "Update Student", new Color(37, 99, 235));

        JButton deleteButton = createButton(
                "Delete Student", new Color(220, 38, 38));

        JButton backButton = createButton(
                "Back to Dashboard", new Color(71, 85, 105));

        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Button Actions

        searchButton.addActionListener(e ->
                loadStudents(searchField.getText().trim()));

        searchField.addActionListener(e ->
                loadStudents(searchField.getText().trim()));

        refreshButton.addActionListener(e -> {

            searchField.setText("");
            loadStudents("");
        });

        updateButton.addActionListener(e -> updateStudent());

        deleteButton.addActionListener(e -> deleteStudent());

        backButton.addActionListener(e -> {

            new AdminDashboardGUI().setVisible(true);

            dispose();
        });

        // Load All Students

        loadStudents("");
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

    // 1. View and Search Students

    private void loadStudents(String keyword) {

        model.setRowCount(0);

        String sql = "SELECT student_id, name, email, "
                + "phone, department, cgpa "
                + "FROM students "
                + "WHERE name LIKE ? OR email LIKE ? "
                + "ORDER BY student_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("department"),
                            rs.getBigDecimal("cgpa")
                    });
                }
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // 2. Update Student

    private void updateStudent() {

        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {

            showError("Please select a student first!");
            return;
        }

        // Convert sorted table row to model row

        int row = studentTable.convertRowIndexToModel(
                selectedRow);

        int studentId = Integer.parseInt(
                model.getValueAt(row, 0).toString());

        JTextField nameField = new JTextField(
                getCellText(row, 1));

        JTextField phoneField = new JTextField(
                getCellText(row, 3));

        JTextField departmentField = new JTextField(
                getCellText(row, 4));

        JTextField cgpaField = new JTextField(
                getCellText(row, 5));

        JPanel panel = new JPanel(
                new GridLayout(4, 2, 10, 10));

        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Phone Number:"));
        panel.add(phoneField);

        panel.add(new JLabel("Department:"));
        panel.add(departmentField);

        panel.add(new JLabel("CGPA:"));
        panel.add(cgpaField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update Student - ID: " + studentId,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {

            return;
        }

        String name = nameField.getText().trim();

        String phone = phoneField.getText().trim();

        String department =
                departmentField.getText().trim();

        String cgpaText = cgpaField.getText().trim();

        // Validation

        if (name.isEmpty() || phone.isEmpty()
                || department.isEmpty() || cgpaText.isEmpty()) {

            showError("All fields are required!");
            return;
        }

        if (name.length() > 100 || department.length() > 50) {

            showError("Name or department is too long!");
            return;
        }

        if (!phone.matches("[0-9]{10}")) {

            showError("Enter a valid 10-digit phone number!");
            return;
        }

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

        // Update Database

        String sql = "UPDATE students SET name = ?, "
                + "phone = ?, department = ?, cgpa = ? "
                + "WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, department);
            ps.setDouble(4, cgpa);
            ps.setInt(5, studentId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Student Updated Successfully!");

                loadStudents(searchField.getText().trim());

            } else {

                showError("Student Not Found!");
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // 3. Delete Student

    private void deleteStudent() {

        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {

            showError("Please select a student first!");
            return;
        }

        int row = studentTable.convertRowIndexToModel(
                selectedRow);

        int studentId = Integer.parseInt(
                model.getValueAt(row, 0).toString());

        String name = getCellText(row, 1);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + name + "?\n"
                        + "This action cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        String sql = "DELETE FROM students "
                + "WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Student Deleted Successfully!");

                loadStudents(searchField.getText().trim());

            } else {

                showError("Student Not Found!");
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {

                showError(
                        "Cannot delete this student because "
                        + "job applications are associated "
                        + "with this account!");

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

    // Error Message

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
