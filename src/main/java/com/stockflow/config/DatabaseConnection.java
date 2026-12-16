package com.stockflow.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = setting(
            "STOCKFLOW_DB_URL", "jdbc:mysql://localhost:3306/stockflow_db");
    private static final String USER = setting("STOCKFLOW_DB_USER", "root");
    private static final String PASSWORD = setting("STOCKFLOW_DB_PASSWORD", "");

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
