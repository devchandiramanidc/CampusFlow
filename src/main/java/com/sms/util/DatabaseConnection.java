package com.sms.util;

import com.sms.exception.DatabaseException;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton Database Connection Manager for JDBC.
 * Reads configurations from db.properties and manages MySQL connections.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Properties properties;

    private String url;
    private String user;
    private String password;
    private String driver;

    private DatabaseConnection() {
        loadProperties();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private void loadProperties() {
        properties = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (Exception e) {
            System.err.println("Warning: db.properties not loaded from classpath, using defaults: " + e.getMessage());
        }

        this.url = properties.getProperty("db.url", "jdbc:mysql://localhost:3306/student_management_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        this.user = properties.getProperty("db.user", "root");
        this.password = properties.getProperty("db.password", "");
        this.driver = properties.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

        try {
            Class.forName(this.driver);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found on classpath: " + e.getMessage());
        }
    }

    /**
     * Updates database connection credentials at runtime (e.g., from GUI settings dialog).
     */
    public void updateCredentials(String host, String port, String dbName, String user, String password) {
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        this.user = user;
        this.password = password;
    }

    /**
     * Obtains a new database connection.
     * Callers must close connection using try-with-resources.
     */
    public Connection getConnection() throws DatabaseException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to MySQL database at " + url + ". Details: " + e.getMessage(), e);
        }
    }

    /**
     * Tests if connection can be established.
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}
