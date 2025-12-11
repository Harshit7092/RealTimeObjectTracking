package com.project.rttracking.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnectionManager {

    // Use the database name you created (tracking_db)
    private static final String URL =
            "jdbc:mysql://localhost:3306/tracking_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";         // your DB username
    private static final String PASSWORD = "Harshit@1234"; // your DB password

    private DBConnectionManager() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
