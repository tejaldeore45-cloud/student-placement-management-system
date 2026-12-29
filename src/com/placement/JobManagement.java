
package com.placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class JobManagement {

    public static void addJob(Scanner sc) {

        System.out.println("\n===== ADD JOB =====");

        CompanyManagement.viewCompanies();

        System.out.print("Enter Company ID: ");
        int companyId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Job Role: ");
        String role = sc.nextLine();

        System.out.print("Enter Salary Package (LPA): ");
        double salary = sc.nextDouble();

        System.out.print("Enter Minimum CGPA: ");
        double cgpa = sc.nextDouble();
        sc.nextLine();

        if (!Double.isFinite(cgpa) || cgpa < 0 || cgpa > 10) {
            System.out.println("Invalid CGPA!");
            return;
        }

        if (!Double.isFinite(salary) || salary <= 0) {
            System.out.println("Invalid Salary Package!");
            return;
        }

        String sql = "INSERT INTO jobs "
                + "(company_id, job_role, `package`, eligibility_cgpa) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, companyId);
            ps.setString(2, role);
            ps.setDouble(3, salary);
            ps.setDouble(4, cgpa);

            ps.executeUpdate();

            System.out.println("Job Added Successfully!");

        } catch (Exception e) {

            System.out.println("Job Addition Failed!");
            System.out.println(e.getMessage());
        }
    }

    public static void viewJobs() {

        String sql = "SELECT jobs.job_id, companies.company_name, "
                + "companies.location, jobs.job_role, "
                + "jobs.`package`, jobs.eligibility_cgpa "
                + "FROM jobs INNER JOIN companies "
                + "ON jobs.company_id = companies.company_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL JOBS =====");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("----------------------------");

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

                System.out.println("----------------------------");
            }

            if (!found) {
                System.out.println("No Jobs Available!");
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public static void updateJob(Scanner sc) {

        System.out.println("\n===== UPDATE JOB =====");

        viewJobs();

        System.out.print("Enter Job ID: ");
        int jobId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New Job Role: ");
        String role = sc.nextLine();

        System.out.print("Enter New Package (LPA): ");
        double salary = sc.nextDouble();

        System.out.print("Enter New Minimum CGPA: ");
        double cgpa = sc.nextDouble();
        sc.nextLine();

        if (!Double.isFinite(cgpa) || cgpa < 0 || cgpa > 10) {
            System.out.println("Invalid CGPA!");
            return;
        }

        if (!Double.isFinite(salary) || salary <= 0) {
            System.out.println("Invalid Salary Package!");
            return;
        }

        String sql = "UPDATE jobs SET job_role = ?, "
                + "`package` = ?, eligibility_cgpa = ? "
                + "WHERE job_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, role);
            ps.setDouble(2, salary);
            ps.setDouble(3, cgpa);
            ps.setInt(4, jobId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Job Updated Successfully!");
            } else {
                System.out.println("Job Not Found!");
            }

        } catch (Exception e) {

            System.out.println("Update Failed!");
            System.out.println(e.getMessage());
        }
    }

    public static void deleteJob(Scanner sc) {

        System.out.println("\n===== DELETE JOB =====");

        viewJobs();

        System.out.print("Enter Job ID: ");
        int jobId = sc.nextInt();
        sc.nextLine();

        System.out.print("Are you sure? (yes/no): ");
        String confirm = sc.nextLine();

        if (!confirm.equalsIgnoreCase("yes")) {

            System.out.println("Deletion Cancelled!");
            return;
        }

        String sql = "DELETE FROM jobs WHERE job_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, jobId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Job Deleted Successfully!");
            } else {
                System.out.println("Job Not Found!");
            }

        } catch (Exception e) {

            System.out.println("Deletion Failed!");
            System.out.println(e.getMessage());
        }
    }
}
