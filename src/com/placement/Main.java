
package com.placement;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int choice = 0;

        while (choice != 4) {

            System.out.println("\n================================");
            System.out.println(" STUDENT PLACEMENT MANAGEMENT");
            System.out.println("================================");

            System.out.println("1. Student Registration");
            System.out.println("2. Student Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    StudentRegistration.registerStudent(sc);
                    break;

                case 2:
                    StudentLogin.loginStudent(sc);
                    break;

                case 3:
                    AdminLogin.loginAdmin(sc);
                    break;

                case 4:
                    System.out.println("Thank you!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }
        }

        sc.close();
    }
}
