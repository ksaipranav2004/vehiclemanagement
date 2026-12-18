package com.demo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Creates a fresh JDBC connection for each DAO operation. */
public final class DBConnection {
    // Change these three settings to match your local MySQL installation.
    private static final String URL = "jdbc:mysql://localhost:3306/vehicle_db";
    private static final String USER = "root";
    private static final String PASSWORD = "932004";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J is not available.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
