package model.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import static model.datasource.DatabaseInitializer.loadProperties;

public class DatabaseConnection {

    private static Connection conn = null;

    public static Connection getConnection() {
        Properties props = loadProperties();

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        try {
            // если соединение отсутствует или закрыто — создаём новое
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(url, user, password);
            }
        } catch (SQLException e) {
            System.out.println("Connection failed.");
            e.printStackTrace();
        }

        return conn;
    }


    // Method to close the database connection when the application is shutting down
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
                conn = null; // ← важно!
            }
        }
    }

}