
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class AdminSetup {

    public static void createAdmin(Scanner sc) {

        System.out.println("===== CREATE ADMIN =====");

        System.out.print("Enter Admin Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Admin Password: ");
        String password = sc.nextLine();

        String sql = "INSERT INTO admin (username, password) "
                + "VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2,
                    StudentRegistration.hashPassword(password));

            ps.executeUpdate();

            System.out.println("Admin Created Successfully!");

        } catch (Exception e) {

            System.out.println("Admin Creation Failed!");
            System.out.println(e.getMessage());
        }
    }
}
