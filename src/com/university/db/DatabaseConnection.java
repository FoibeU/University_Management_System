package com.university.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Opens connections to PostgreSQL.
 * The URL, user and password are read from a .env file in the project folder,
 * so the real password is never written in the code or pushed to GitHub.
 *
 * .env example:
 *   DB_URL=jdbc:postgresql://localhost:5432/university_db
 *   DB_USER=postgres
 *   DB_PASSWORD=your_password
 */
public class DatabaseConnection {

    private static final Map<String, String> settings = loadEnvFile(".env");

    public static Connection getConnection() throws SQLException {
        String url = get("DB_URL", "jdbc:postgresql://localhost:5432/university_db");
        String user = get("DB_USER", "postgres");
        String password = get("DB_PASSWORD", null);
        if (password == null) {
            throw new SQLException("DB_PASSWORD is missing. Create a .env file in the project folder "
                    + "(copy .env.example) and put your PostgreSQL password in it.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    /** Uses the .env value first, then a system environment variable, then the default. */
    private static String get(String key, String defaultValue) {
        String value = settings.get(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    /** Reads KEY=VALUE lines. Empty lines and lines starting with # are skipped. */
    private static Map<String, String> loadEnvFile(String fileName) {
        Map<String, String> values = new HashMap<>();
        Path path = Paths.get(fileName);
        if (!Files.exists(path)) {
            return values;
        }
        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int equals = line.indexOf('=');
                String key = line.substring(0, equals).trim();
                String value = line.substring(equals + 1).trim();
                values.put(key, value);
            }
        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return values;
    }
}
