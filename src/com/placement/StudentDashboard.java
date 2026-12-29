
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class StudentDashboard {


public static void showDashboard(Scanner sc, int studentId) {

    int choice = 0;

    while (choice != 6) {

        System.out.println("\n===== STUDENT DASHBOARD =====");

        System.out.println("1. View My Profile");
        System.out.println("2. View All Jobs");
        System.out.println("3. View Eligible Jobs");
        System.out.println("4. Apply For Job");
        System.out.println("5. View My Applications");
        System.out.println("6. Logout");

        System.out.print("Enter your choice: ");

        if (!sc.hasNextInt()) {

            sc.nextLine();
            System.out.println("Invalid Choice!");
            continue;
        }

        choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {

            case 1:
                viewProfile(studentId);
                break;

            case 2:
                JobManagement.viewJobs();
                break;

            case 3:
                viewEligibleJobs(studentId);
                break;

            case 4:
                ApplicationManagement.applyForJob(sc, studentId);
                break;

            case 5:
                ApplicationManagement.viewMyApplications(studentId);
                break;

            case 6:
                System.out.println("Logout Successful!");
                break;

            default:
                System.out.println("Invalid Choice!");
        }
    }
}


    public static void viewProfile(int studentId) {

        String sql = "SELECT student_id, name, email, "
                + "phone, department, cgpa "
                + "FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== MY PROFILE =====");

                if (rs.next()) {

                    System.out.println("Student ID: "
                            + rs.getInt("student_id"));

                    System.out.println("Name: "
                            + rs.getString("name"));

                    System.out.println("Email: "
                            + rs.getString("email"));

                    System.out.println("Phone: "
                            + rs.getString("phone"));

                    System.out.println("Department: "
                            + rs.getString("department"));

                    System.out.println("CGPA: "
                            + rs.getDouble("cgpa"));

                } else {

                    System.out.println("Student Not Found!");
                }
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public static void viewEligibleJobs(int studentId) {

        String sql = "SELECT jobs.job_id, "
                + "companies.company_name, "
                + "companies.location, jobs.job_role, "
                + "jobs.`package`, jobs.eligibility_cgpa "
                + "FROM jobs INNER JOIN companies "
                + "ON jobs.company_id = companies.company_id "
                + "WHERE jobs.eligibility_cgpa <= "
                + "(SELECT cgpa FROM students "
                + "WHERE student_id = ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== ELIGIBLE JOBS =====");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("-------------------------");

                    System.out.println("Job ID: "
                            + rs.getInt("job_id"));

                    System.out.println("Company: "
                            + rs.getString("company_name"));

                    System.out.println("Location: "
                            + rs.getString("location"));

                    System.out.println("Job Role: "
                            + rs.getString("job_role"));

                    System.out.println("Package: "
                            + rs.getDouble("package") + " LPA");

                    System.out.println("Minimum CGPA: "
                            + rs.getDouble("eligibility_cgpa"));

                    System.out.println("-------------------------");
                }

                if (!found) {

                    System.out.println("No Eligible Jobs Found!");
                }
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }
}
