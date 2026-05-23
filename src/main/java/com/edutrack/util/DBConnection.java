package com.edutrack.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnection {

    private static HikariDataSource dataSource;

    // Static block — runs once when class is first loaded
    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/edutrack" +
                "?useSSL=false&serverTimezone=UTC");
        config.setUsername("root");         // change to your MySQL username
        config.setPassword("987UIop@#$"); // change to your MySQL password
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setPoolName("EduTrackPool");

        dataSource = new HikariDataSource(config);
        System.out.println("[DB] Connection pool initialized ✅");
    }

    // Call this anywhere to get a connection
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    // Call this when app exits
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("[DB] Connection pool shut down ✅");
        }
    }
}