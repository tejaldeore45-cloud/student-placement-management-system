
package com.placement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/placement_management";

    private static final String USER =
            System.getenv("MYSQL_USER");

    private static final String PASSWORD =
            System.getenv("MYSQL_PASSWORD");

    public static Connection getConnection()
            throws SQLException {

        if (USER == null || USER.isBlank()) {

            throw new SQLException(
                    "MYSQL_USER environment variable is missing!");
        }

        if (PASSWORD == null || PASSWORD.isEmpty()) {

            throw new SQLException(
                    "MYSQL_PASSWORD environment variable is missing!");
        }

        return DriverManager.getConnection(
                URL, USER, PASSWORD);
    }
}
