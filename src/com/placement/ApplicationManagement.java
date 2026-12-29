
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ApplicationManagement {

    public static void applyForJob(Scanner sc, int studentId) {

        System.out.println("\n===== APPLY FOR JOB =====");

        StudentDashboard.viewEligibleJobs(studentId);

        System.out.print("Enter Job ID: ");

        if (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.println("Invalid Job ID!");
            return;
        }

        int jobId = sc.nextInt();
        sc.nextLine();

        String checkSql = "SELECT students.cgpa, "
                + "jobs.eligibility_cgpa "
                + "FROM students CROSS JOIN jobs "
                + "WHERE students.student_id = ? "
                + "AND jobs.job_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(checkSql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    System.out.println("Student or Job Not Found!");
                    return;
                }

                if (rs.getBigDecimal("cgpa") == null
                        || rs.getBigDecimal("eligibility_cgpa") == null) {

                    System.out.println("Eligibility Information Missing!");
                    return;
                }

                double studentCgpa = rs.getDouble("cgpa");

                double requiredCgpa =
                        rs.getDouble("eligibility_cgpa");

                if (studentCgpa < requiredCgpa) {

                    System.out.println("You are not eligible for this job!");
                    return;
                }
            }

            String insertSql = "INSERT INTO applications "
                    + "(student_id, job_id, status) "
                    + "VALUES (?, ?, 'Pending')";

            try (PreparedStatement insertPs =
                    con.prepareStatement(insertSql)) {

                insertPs.setInt(1, studentId);
                insertPs.setInt(2, jobId);

                insertPs.executeUpdate();

                System.out.println("Application Submitted Successfully!");
                System.out.println("Application Status: Pending");
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                System.out.println("You have already applied for this job!");

            } else {

                System.out.println("Application Failed!");
                System.out.println(e.getMessage());
            }
        }
    }

    public static void viewMyApplications(int studentId) {

        String sql = "SELECT applications.application_id, "
                + "companies.company_name, jobs.job_role, "
                + "jobs.`package`, applications.status "
                + "FROM applications "
                + "INNER JOIN jobs "
                + "ON applications.job_id = jobs.job_id "
                + "INNER JOIN companies "
                + "ON jobs.company_id = companies.company_id "
                + "WHERE applications.student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== MY APPLICATIONS =====");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("--------------------------");

                    System.out.println("Application ID: "
                            + rs.getInt("application_id"));

                    System.out.println("Company: "
                            + rs.getString("company_name"));

                    System.out.println("Job Role: "
                            + rs.getString("job_role"));

                    System.out.println("Package: "
                            + rs.getDouble("package") + " LPA");

                    System.out.println("Status: "
                            + rs.getString("status"));

                    System.out.println("--------------------------");
                }

                if (!found) {

                    System.out.println("No Applications Found!");
                }
            }

        } catch (SQLException e) {

            System.out.println(e.getMessage());
        }
    }
}
