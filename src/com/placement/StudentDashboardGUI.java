
package com.placement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentDashboardGUI extends JFrame {

    private final int studentId;
    private final String studentName;

    private JPanel contentPanel;
    private JLabel pageTitle;

    private final Color darkBlue = new Color(15, 23, 42);
    private final Color sidebarColor = new Color(30, 41, 59);
    private final Color blue = new Color(37, 99, 235);

    public StudentDashboardGUI(int studentId, String studentName) {

        this.studentId = studentId;
        this.studentName = studentName;

        setTitle("Student Dashboard");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("STUDENT DASHBOARD");

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel welcome = new JLabel("Welcome, " + studentName);

        welcome.setFont(new Font("Arial", Font.PLAIN, 16));
        welcome.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Sidebar Panel

        JPanel sidebar = new JPanel();

        sidebar.setBackground(sidebarColor);

        sidebar.setPreferredSize(new Dimension(220, 0));

        sidebar.setLayout(new GridLayout(6, 1, 0, 15));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 25, 15));

        JButton profileButton = createButton("My Profile", blue);

        JButton jobsButton = createButton("All Jobs", blue);

        JButton eligibleButton = createButton("Eligible Jobs", blue);

        JButton applyButton = createButton("Apply For Job", blue);

        JButton applicationsButton =
                createButton("My Applications", blue);

        JButton logoutButton =
                createButton("Logout", new Color(220, 38, 38));

        sidebar.add(profileButton);
        sidebar.add(jobsButton);
        sidebar.add(eligibleButton);
        sidebar.add(applyButton);
        sidebar.add(applicationsButton);
        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);

        // Main Content Panel

        contentPanel = new JPanel(new BorderLayout(10, 15));

        contentPanel.setBackground(new Color(241, 245, 249));

        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(contentPanel, BorderLayout.CENTER);

        // Button Actions

        profileButton.addActionListener(e -> viewProfile());

        jobsButton.addActionListener(e -> viewJobs(false));

        eligibleButton.addActionListener(e -> viewJobs(true));

        applyButton.addActionListener(e -> applyForJob());

        applicationsButton.addActionListener(
                e -> viewMyApplications());

        logoutButton.addActionListener(e -> logout());

        // Display profile by default

        viewProfile();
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

    // Change Content Panel

    private void preparePanel(String title) {

        contentPanel.removeAll();

        pageTitle = new JLabel(title);

        pageTitle.setFont(
                new Font("Arial", Font.BOLD, 24));

        pageTitle.setForeground(darkBlue);

        contentPanel.add(pageTitle, BorderLayout.NORTH);
    }

    // Display Database Records in JTable

    private void displayTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setFont(new Font("Arial", Font.PLAIN, 14));

        table.setRowHeight(32);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        table.getTableHeader().setBackground(sidebarColor);

        table.getTableHeader().setForeground(Color.WHITE);

        table.setAutoCreateRowSorter(true);

        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(table);

        contentPanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // Create Non-Editable Table

    private DefaultTableModel createModel(String[] columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };
    }

    // 1. View My Profile

    private void viewProfile() {

        preparePanel("My Profile");

        String[] columns = {"Field", "Details"};

        DefaultTableModel model = createModel(columns);

        String sql = "SELECT student_id, name, email, "
                + "phone, department, cgpa "
                + "FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    model.addRow(new Object[]{
                            "Student ID", rs.getInt("student_id")});

                    model.addRow(new Object[]{
                            "Full Name", rs.getString("name")});

                    model.addRow(new Object[]{
                            "Email", rs.getString("email")});

                    model.addRow(new Object[]{
                            "Phone", rs.getString("phone")});

                    model.addRow(new Object[]{
                            "Department", rs.getString("department")});

                    model.addRow(new Object[]{
                            "CGPA", rs.getBigDecimal("cgpa")});
                }
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }

        displayTable(model);
    }

    // 2 and 3. View All Jobs / Eligible Jobs

    private void viewJobs(boolean eligibleOnly) {

        if (eligibleOnly) {

            preparePanel("Eligible Jobs");

        } else {

            preparePanel("All Job Opportunities");
        }

        String[] columns = {
                "Job ID",
                "Company",
                "Location",
                "Job Role",
                "Package (LPA)",
                "Minimum CGPA"
        };

        DefaultTableModel model = createModel(columns);

        String sql = "SELECT j.job_id, c.company_name, "
                + "c.location, j.job_role, "
                + "j.`package`, j.eligibility_cgpa "
                + "FROM jobs j "
                + "INNER JOIN companies c "
                + "ON j.company_id = c.company_id";

        if (eligibleOnly) {

            sql += " WHERE j.eligibility_cgpa <= "
                    + "(SELECT cgpa FROM students "
                    + "WHERE student_id = ?)";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (eligibleOnly) {

                ps.setInt(1, studentId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                            rs.getInt("job_id"),
                            rs.getString("company_name"),
                            rs.getString("location"),
                            rs.getString("job_role"),
                            rs.getBigDecimal("package"),
                            rs.getBigDecimal("eligibility_cgpa")
                    });
                }
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }

        displayTable(model);
    }

    // 4. Apply For Job

    private void applyForJob() {

        viewJobs(true);

        String input = JOptionPane.showInputDialog(
                this, "Enter eligible Job ID:");

        if (input == null) {

            return;
        }

        int jobId;

        try {

            jobId = Integer.parseInt(input.trim());

            if (jobId <= 0) {

                showError("Enter a valid Job ID!");
                return;
            }

        } catch (NumberFormatException e) {

            showError("Enter a valid Job ID!");
            return;
        }

        // Insert only if student is eligible

        String sql = "INSERT INTO applications "
                + "(student_id, job_id, status) "
                + "SELECT s.student_id, j.job_id, 'Pending' "
                + "FROM students s CROSS JOIN jobs j "
                + "WHERE s.student_id = ? "
                + "AND j.job_id = ? "
                + "AND s.cgpa >= j.eligibility_cgpa";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Application Submitted Successfully!\n"
                                + "Status: Pending",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                viewMyApplications();

            } else {

                showError("Invalid Job ID or you are not eligible!");
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                showError("You have already applied for this job!");

            } else {

                showError(e.getMessage());
            }
        }
    }

    // 5. View My Applications

    private void viewMyApplications() {

        preparePanel("My Applications");

        String[] columns = {
                "Application ID",
                "Company",
                "Job Role",
                "Package (LPA)",
                "Status"
        };

        DefaultTableModel model = createModel(columns);

        String sql = "SELECT a.application_id, "
                + "c.company_name, j.job_role, "
                + "j.`package`, a.status "
                + "FROM applications a "
                + "INNER JOIN jobs j "
                + "ON a.job_id = j.job_id "
                + "INNER JOIN companies c "
                + "ON j.company_id = c.company_id "
                + "WHERE a.student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                            rs.getInt("application_id"),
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

        displayTable(model);
    }

    // 6. Logout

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

    // Error Message

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
