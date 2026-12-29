
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class AdminLogin {

    public static void loginAdmin(Scanner sc) {

        System.out.println("\n===== ADMIN LOGIN =====");

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String sql = "SELECT * FROM admin WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String storedPassword = rs.getString("password");

                if (StudentLogin.verifyPassword(
                        password, storedPassword)) {

                    System.out.println("Admin Login Successful!");
                    System.out.println("Welcome, " + username);
                    AdminDashboard.showDashboard(sc);

                } else {

                    System.out.println("Invalid Username or Password!");
                }

            } else {

                System.out.println("Invalid Username or Password!");
            }

        } catch (Exception e) {

            System.out.println("Admin Login Failed!");
            System.out.println(e.getMessage());
        }
    }
}
