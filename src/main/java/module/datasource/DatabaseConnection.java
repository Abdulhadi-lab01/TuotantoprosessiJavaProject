package module.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import static module.datasource.DatabaseInitializer.loadProperties;

public class DatabaseConnection {

    private static Connection conn = null;

    public static Connection getConnection() {
        // Load database connection properties from application.properties
        Properties props = loadProperties();

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        // Check if connection already exists
        if (conn==null) {
            // connect if necessary
            try {
                conn = DriverManager.getConnection(url, user, password);
            } catch (SQLException e) {
                System.out.println("Connection failed.");
                e.printStackTrace();
            }
            return conn;
        }
        else {
            return conn;
        }
    }

    // Method to close the database connection when the application is shutting down
    public static void terminate() {
        Connection conn = getConnection();

        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    System.out.println("Database connection closed.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

}