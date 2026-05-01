package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection provider.
 *
 * Note: Oracle JDBC will be loaded automatically when the driver JAR is present
 * on the classpath. (You don't need Class.forName in modern JDBC.)
 */
public final class DBConnection {
    private static DBConnection instance;
    private static volatile String runtimeUrl;
    private static volatile String runtimeUsername;
    private static volatile String runtimePassword;

    // Defaults (can be overridden by env vars or -D JVM properties)
    private static final String DEFAULT_URL = "jdbc:oracle:thin:@//192.168.31.24:1521/xepdb1";
    private static final String DEFAULT_USERNAME = "asfa";
    private static final String DEFAULT_PASSWORD_PLACEHOLDER = "asfa123";

    private DBConnection() {
        // Prevent direct instantiation
    }

    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Gets a new DB connection.
     * Caller should close it via try-with-resources.
     */
    public Connection getConnection() throws SQLException {
        String url = firstNonBlank(runtimeUrl, resolve("DB_URL", "db.url", DEFAULT_URL));
        String username = firstNonBlank(runtimeUsername, resolve("DB_USERNAME", "db.username", DEFAULT_USERNAME));
        String password = firstNonBlank(runtimePassword, resolve("DB_PASSWORD", "db.password", DEFAULT_PASSWORD_PLACEHOLDER));

        if (password == null || password.trim().isEmpty()) {
            throw new SQLException(
                    "Database password is not configured. " +
                    "Set DB_PASSWORD env var, or run with -Ddb.password=..., " +
                    "or update DBConnection default password."
            );
        }

        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException ex) {
            String msg = ex.getMessage() == null ? "" : ex.getMessage();
            if (msg.contains("ORA-01017")) {
                throw new SQLException("Invalid Oracle username/password (ORA-01017). Please verify DB credentials.", ex);
            }
            if (msg.contains("ORA-12514") || msg.contains("ORA-12541") || msg.contains("ORA-12154")) {
                throw new SQLException("Oracle listener/service not reachable. Check DB URL, service name, and running Oracle instance.", ex);
            }
            throw ex;
        }
    }

    private String resolve(String envKey, String propertyKey, String fallback) {
        String propValue = System.getProperty(propertyKey);
        if (propValue != null && !propValue.trim().isEmpty()) {
            return propValue.trim();
        }
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.trim().isEmpty()) {
            return envValue.trim();
        }
        return fallback;
    }

    private String firstNonBlank(String preferred, String fallback) {
        if (preferred != null && !preferred.trim().isEmpty()) {
            return preferred.trim();
        }
        return fallback;
    }

    /**
     * Allows UI to set DB credentials at runtime (for current app session).
     */
    public static void setRuntimeCredentials(String url, String username, String password) {
        runtimeUrl = url;
        runtimeUsername = username;
        runtimePassword = password;
    }
}
