package database;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseInitializer {

    private static final String URL = "jdbc:mariadb://localhost:3306/tuotantoprosessi";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static void initialize() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            InputStream is = DatabaseInitializer.class.getResourceAsStream("/database/schema.sql");
            if (is == null) {
                throw new RuntimeException("schema.sql not found in resources/database/");
            }

            String sql = new BufferedReader(new InputStreamReader(is))
                    .lines()
                    .collect(Collectors.joining("\n"));

            String[] commands = sql.split(";");

            try (Statement stmt = conn.createStatement()) {
                for (String command : commands) {
                    String trimmed = command.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }

            System.out.println("Database initialized successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Database initialization failed.", e);
        }
    }
}

// TODO: add to main method of simulator to initialize database before running
/* public static void main(String[] args) {
    DatabaseInitializer.initialize();
    // run simulator
    } */
