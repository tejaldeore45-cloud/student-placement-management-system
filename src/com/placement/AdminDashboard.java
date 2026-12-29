
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class AdminDashboard {


public static void showDashboard(Scanner sc) {

    int choice = 0;

    while (choice != 15) {

        System.out.println("\n===== ADMIN DASHBOARD =====");

        System.out.println("1. View All Students");
        System.out.println("2. Search Student");
        System.out.println("3. Update Student Details");
        System.out.println("4. Delete Student");
        System.out.println("5. Add Company");
        System.out.println("6. View Companies");
        System.out.println("7. Update Company");
        System.out.println("8. Delete Company");
        System.out.println("9. Add Job");
        System.out.println("10. View Jobs");
        System.out.println("11. Update Job");
        System.out.println("12. Delete Job");
        System.out.println("13. View All Applications");
        System.out.println("14. Update Application Status");
        System.out.println("15. Logout");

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
                viewStudents();
                break;

            case 2:
                searchStudent(sc);
                break;

            case 3:
                updateStudent(sc);
                break;

            case 4:
                deleteStudent(sc);
                break;

            case 5:
                CompanyManagement.addCompany(sc);
                break;

            case 6:
                CompanyManagement.viewCompanies();
                break;

            case 7:
                CompanyManagement.updateCompany(sc);
                break;

            case 8:
                CompanyManagement.deleteCompany(sc);
                break;

            case 9:
                JobManagement.addJob(sc);
                break;

            case 10:
                JobManagement.viewJobs();
                break;

            case 11:
                JobManagement.updateJob(sc);
                break;

            case 12:
                JobManagement.deleteJob(sc);
                break;

            case 13:
                AdminApplicationManagement.viewAllApplications();
                break;

            case 14:
                AdminApplicationManagement.updateApplicationStatus(sc);
                break;

            case 15:
                System.out.println("Logout Successful!");
                break;

            default:
                System.out.println("Invalid Choice!");
        }
    }
}

    public static void viewStudents() {

        String sql = "SELECT student_id, name, email, "
                + "phone, department, cgpa FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL STUDENTS =====");

            boolean found = false;

            while (rs.next()) {

                found = true;
                displayStudent(rs);
            }

            if (!found) {
                System.out.println("No Students Found!");
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public static void searchStudent(Scanner sc) {

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine();

        String sql = "SELECT student_id, name, email, "
                + "phone, department, cgpa "
                + "FROM students WHERE name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;
                    displayStudent(rs);
                }

                if (!found) {
                    System.out.println("Student Not Found!");
                }
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public static void displayStudent(ResultSet rs)
            throws Exception {

        System.out.println("----------------------------");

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

        System.out.println("----------------------------");
    }
    

public static void updateStudent(Scanner sc) {

    System.out.println("\n===== UPDATE STUDENT =====");

    System.out.print("Enter Student ID: ");
    int id = sc.nextInt();
    sc.nextLine();

    System.out.print("Enter New Name: ");
    String name = sc.nextLine();

    System.out.print("Enter New Phone Number: ");
    String phone = sc.nextLine();

    System.out.print("Enter New Department: ");
    String department = sc.nextLine();

    System.out.print("Enter New CGPA: ");

    if (!sc.hasNextDouble()) {
        sc.nextLine();
        System.out.println("Invalid CGPA!");
        return;
    }

    double cgpa = sc.nextDouble();
    sc.nextLine();

    if (!Double.isFinite(cgpa) || cgpa < 0 || cgpa > 10) {
        System.out.println("Invalid CGPA!");
        return;
    }

    String sql = "UPDATE students SET name = ?, "
            + "phone = ?, department = ?, cgpa = ? "
            + "WHERE student_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, name);
        ps.setString(2, phone);
        ps.setString(3, department);
        ps.setDouble(4, cgpa);
        ps.setInt(5, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Student Updated Successfully!");
        } else {
            System.out.println("Student Not Found!");
        }

    } catch (Exception e) {

        System.out.println("Update Failed!");
        System.out.println(e.getMessage());
    }
}


public static void deleteStudent(Scanner sc) {

    System.out.println("\n===== DELETE STUDENT =====");

    System.out.print("Enter Student ID: ");
    int id = sc.nextInt();
    sc.nextLine();

    System.out.print("Are you sure? (yes/no): ");
    String confirm = sc.nextLine();

    if (!confirm.equalsIgnoreCase("yes")) {
        System.out.println("Deletion Cancelled!");
        return;
    }

    String sql = "DELETE FROM students WHERE student_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Student Deleted Successfully!");
        } else {
            System.out.println("Student Not Found!");
        }

    } catch (Exception e) {

        System.out.println("Deletion Failed!");
        System.out.println(e.getMessage());
    }



}

}
