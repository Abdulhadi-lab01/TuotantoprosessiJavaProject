package model.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import static model.datasource.DatabaseInitializer.loadProperties;

/**
 * Manages database connections using a singleton pattern.
 * Provides a shared connection instance for database operations.
 */
public class DatabaseConnection {

    private static Connection conn = null;

    /**
     * Retrieves the database connection. Creates a new connection if none exists or if the current one is closed.
     *
     * @return the active database Connection object
     */
    public static Connection getConnection() {
        Properties props = loadProperties();

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        try {
            // If connection is absent or closed, create a new one
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(url, user, password);
            }
        } catch (SQLException e) {
            System.out.println("Connection failed.");
            e.printStackTrace();
        }

        return conn;
    }


    /**
     * Closes the database connection when the application is shutting down.
     * Ensures proper cleanup and resource release.
     */
    public static void terminate() {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    System.out.println("Database connection closed.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                conn = null; // Important: reset the connection reference
            }
        }
    }

}