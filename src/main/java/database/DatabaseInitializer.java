package database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Properties;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

public class DatabaseInitializer {

    private static Properties loadProperties() {
        try (InputStream is = DatabaseInitializer.class.getResourceAsStream("/application.properties")) {
            if (is == null) {
                throw new RuntimeException("application.properties not found in resources/");
            }
            Properties props = new Properties();
            props.load(is);
            return props;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
    }

    public static void initialize() {
        Properties props = loadProperties();

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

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
