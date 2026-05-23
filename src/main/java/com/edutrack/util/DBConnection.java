package com.edutrack.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static HikariDataSource dataSource;

    static {
        try {
            // Load properties file from classpath
            Properties props = new Properties();

            // getResourceAsStream looks inside
            // src/main/resources automatically
            InputStream input = DBConnection.class
                    .getClassLoader()
                    .getResourceAsStream("db.properties");

            if (input == null) {
                throw new RuntimeException(
                        "db.properties not found in resources. " +
                                "Copy db.properties and fill credentials."
                );
            }

            props.load(input);

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(
                    props.getProperty("db.url")
            );
            config.setUsername(
                    props.getProperty("db.username")
            );
            config.setPassword(
                    props.getProperty("db.password")
            );
            config.setMaximumPoolSize(Integer.parseInt(
                    props.getProperty("db.pool.size", "10")
            ));
            config.setMinimumIdle(Integer.parseInt(
                    props.getProperty("db.pool.min.idle", "2")
            ));
            config.setConnectionTimeout(30000);
            config.setPoolName("EduTrackPool");

            dataSource = new HikariDataSource(config);
            System.out.println(
                    "[DB] Connection pool initialized ✅"
            );

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to load db.properties: "
                            + e.getMessage()
            );
        }
    }

    public static Connection getConnection()
            throws SQLException {
        return dataSource.getConnection();
    }

    public static void shutdown() {
        if (dataSource != null
                && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println(
                    "[DB] Connection pool shut down ✅"
            );
        }
    }
}