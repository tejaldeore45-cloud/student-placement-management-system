
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class CompanyManagement {

    public static void addCompany(Scanner sc) {

        System.out.println("\n===== ADD COMPANY =====");

        System.out.print("Enter Company Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Company Location: ");
        String location = sc.nextLine();

        String sql = "INSERT INTO companies "
                + "(company_name, location) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, location);

            ps.executeUpdate();

            System.out.println("Company Added Successfully!");

        } catch (Exception e) {

            System.out.println("Company Addition Failed!");
            System.out.println(e.getMessage());
        }
    }

    public static void viewCompanies() {

        String sql = "SELECT * FROM companies";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL COMPANIES =====");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("------------------------");

                System.out.println("Company ID: "
                        + rs.getInt("company_id"));

                System.out.println("Company Name: "
                        + rs.getString("company_name"));

                System.out.println("Location: "
                        + rs.getString("location"));

                System.out.println("------------------------");
            }

            if (!found) {
                System.out.println("No Companies Found!");
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public static void updateCompany(Scanner sc) {

        System.out.println("\n===== UPDATE COMPANY =====");

        System.out.print("Enter Company ID: ");

        if (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.println("Invalid ID!");
            return;
        }

        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New Company Name: ");
        String name = sc.nextLine();

        System.out.print("Enter New Location: ");
        String location = sc.nextLine();

        String sql = "UPDATE companies SET company_name = ?, "
                + "location = ? WHERE company_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, location);
            ps.setInt(3, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Company Updated Successfully!");
            } else {
                System.out.println("Company Not Found!");
            }

        } catch (Exception e) {

            System.out.println("Update Failed!");
            System.out.println(e.getMessage());
        }
    }

    public static void deleteCompany(Scanner sc) {

        System.out.println("\n===== DELETE COMPANY =====");

        System.out.print("Enter Company ID: ");

        if (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.println("Invalid ID!");
            return;
        }

        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Are you sure? (yes/no): ");
        String confirm = sc.nextLine();

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Deletion Cancelled!");
            return;
        }

        String sql = "DELETE FROM companies WHERE company_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Company Deleted Successfully!");
            } else {
                System.out.println("Company Not Found!");
            }

        } catch (Exception e) {

            System.out.println("Deletion Failed!");
            System.out.println(e.getMessage());
        }
    }
}
