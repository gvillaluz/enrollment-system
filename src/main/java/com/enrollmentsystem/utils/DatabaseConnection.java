package com.enrollmentsystem.utils;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final Properties properties = new Properties();
    private static HikariDataSource pool;

    static {
        loadProperties();
    }

    private static void loadProperties() {
        File externalFile = new File("database.properties");

        if (!externalFile.exists()) {
            System.out.println("database.properties not found.");
            return;
        }

        try (FileInputStream fs = new FileInputStream(externalFile)) {
            System.out.println("Using external database properties.");
            properties.load(fs);
        } catch (IOException e) {
            System.out.println("Error in loading database properties: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return pool.getConnection();
    }

    public static boolean isPropertiesLoaded() {
        return !properties.isEmpty();
    }

    public static boolean isConnected() {
        // Opens its own connection so the startup check fails fast when MySQL is off.
        try (Connection conn = DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")
        )) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public static void validate() {
        if (!isPropertiesLoaded()) {
            showError(
                    "Configuration Error",
                    """
                            The system could not find the database configuration file.
                            
                            Please make sure that:
                              • The database.properties file exists
                              • Contact your system administrator if the problem persists."""
            );
            return;
        }

        if (!isConnected()) {
            showError(
                    "Database Error",
                    """
                            The system could not connect to the database.
                            
                            Please make sure that:
                              • The database server is running
                              • Your computer is connected to the network
                              • Contact your system administrator if the problem persists."""
            );
            return;
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(properties.getProperty("db.url"));
        config.setUsername(properties.getProperty("db.user"));
        config.setPassword(properties.getProperty("db.password"));
        config.setConnectionTimeout(5000);
        pool = new HikariDataSource(config);
    }

    private static void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("Unable to Start the Application");
        alert.setContentText(content);
        alert.showAndWait();
        Platform.exit();
    }
}
