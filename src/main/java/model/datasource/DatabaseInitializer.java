package model.datasource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Properties;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

/**
 * Handles database initialization by executing schema and data SQL scripts.
 * Loads database connection properties and ensures the database is properly set up.
 */
public class DatabaseInitializer {

    /**
     * Loads database connection properties from application.properties file.
     *
     * @return Properties object containing database configuration
     * @throws RuntimeException if application.properties is not found or cannot be loaded
     */
    static Properties loadProperties() {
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

    /**
     * Checks if a specific database table is empty.
     *
     * @param conn the database connection
     * @param tableName the name of the table to check
     * @return true if the table is empty, false otherwise
     */
    private static boolean isTableEmpty(Connection conn, String tableName) {
        try (Statement stmt = conn.createStatement()) {
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName);
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


    /**
     * Initializes the database by executing the SQL commands in schema.sql.
     * If tables are empty, also loads initial data from data.sql.
     *
     * @throws RuntimeException if database initialization fails
     */
    public static void initialize() {
        Properties props = loadProperties();

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        // Connect to the database and execute the schema.sql commands
        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            // Read the schema.sql file from resources
            InputStream schemaIs = DatabaseInitializer.class.getResourceAsStream("/database/schema.sql");
            // Check if the file was found
            if (schemaIs == null) {
                throw new RuntimeException("schema.sql not found in resources/database/");
            }

            // Read the entire SQL file into a single string
            String sql = new BufferedReader(new InputStreamReader(schemaIs))
                    .lines()
                    .collect(Collectors.joining("\n"));

            String[] commands = sql.split(";");

            // Execute each command separately
            try (Statement stmt = conn.createStatement()) {
                for (String command : commands) {
                    String trimmed = command.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }

            boolean detailsEmpty = isTableEmpty(conn, "details");
            boolean equipmentEmpty = isTableEmpty(conn, "equipment");

            if (detailsEmpty && equipmentEmpty) {
                InputStream dataIs = DatabaseInitializer.class.getResourceAsStream("/database/data.sql");
                if (dataIs == null) {
                    throw new RuntimeException("data.sql not found in resources/module.datasource/");
                }
                String dataSql = new BufferedReader(new InputStreamReader(dataIs))
                        .lines()
                        .collect(Collectors.joining("\n"));
                String[] dataCommands = dataSql.split(";");

                try (Statement stmt = conn.createStatement()) {
                    for (String command : dataCommands) {
                        String trimmed = command.trim();
                        if (!trimmed.isEmpty()) {
                            stmt.execute(trimmed);
                        }
                    }
                }
                System.out.println("Initial data inserted.");
            } else {
                System.out.println("Data already exists. Skipping data insertion.");
            }

            System.out.println("Database initialized successfully.");

            // Note: We do not close the connection here because it will be used by the DatabaseConnector class.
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
