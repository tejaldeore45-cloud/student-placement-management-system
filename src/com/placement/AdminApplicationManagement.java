
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class AdminApplicationManagement {

    public static void viewAllApplications() {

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
                + "ON j.company_id = c.company_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL APPLICATIONS =====");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("--------------------------");

                System.out.println("Application ID: "
                        + rs.getInt("application_id"));

                System.out.println("Student Name: "
                        + rs.getString("name"));

                System.out.println("Email: "
                        + rs.getString("email"));

                System.out.println("CGPA: "
                        + rs.getDouble("cgpa"));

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

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public static void updateApplicationStatus(Scanner sc) {

        System.out.println("\n===== UPDATE APPLICATION STATUS =====");

        viewAllApplications();

        System.out.print("Enter Application ID: ");

        if (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.println("Invalid Application ID!");
            return;
        }

        int id = sc.nextInt();
        sc.nextLine();

        System.out.println("1. Pending");
        System.out.println("2. Shortlisted");
        System.out.println("3. Selected");
        System.out.println("4. Rejected");

        System.out.print("Select New Status: ");

        if (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.println("Invalid Choice!");
            return;
        }

        int choice = sc.nextInt();
        sc.nextLine();

        String status;

        switch (choice) {

            case 1:
                status = "Pending";
                break;

            case 2:
                status = "Shortlisted";
                break;

            case 3:
                status = "Selected";
                break;

            case 4:
                status = "Rejected";
                break;

            default:
                System.out.println("Invalid Choice!");
                return;
        }

        String sql = "UPDATE applications SET status = ? "
                + "WHERE application_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                System.out.println("Status Updated Successfully!");
                System.out.println("New Status: " + status);

            } else {

                System.out.println("Application Not Found!");
            }

        } catch (Exception e) {

            System.out.println("Status Update Failed!");
            System.out.println(e.getMessage());
        }
    }
}
