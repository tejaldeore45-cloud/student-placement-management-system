
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import java.util.Base64;
import java.security.MessageDigest;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class StudentLogin {

    public static void loginStudent(Scanner sc) {

        System.out.println("\n===== STUDENT LOGIN =====");

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String sql = "SELECT * FROM students WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String storedPassword = rs.getString("password");

                if (verifyPassword(password, storedPassword)) {

                    System.out.println("Login Successful!");
                    System.out.println("Welcome, "+ rs.getString("name"));
                    int studentId = rs.getInt("student_id");

                    StudentDashboard.showDashboard(sc, studentId);

                } else {

                    System.out.println("Invalid Email or Password!");
                }

            } else {

                System.out.println("Invalid Email or Password!");
            }

        } catch (Exception e) {

            System.out.println("Login Failed!");
            System.out.println(e.getMessage());
        }
    }

    public static boolean verifyPassword(
            String password, String storedPassword)
            throws Exception {

        String[] parts = storedPassword.split(":");

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] originalHash = Base64.getDecoder().decode(parts[1]);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, 600000, 256);

        byte[] newHash = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();

        spec.clearPassword();

        return MessageDigest.isEqual(originalHash, newHash);
    }
}
