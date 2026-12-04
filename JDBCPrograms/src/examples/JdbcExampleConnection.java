package examples;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Shared connection settings for all JDBC examples. */
public final class JdbcExampleConnection {
    private static final Properties CONFIG = new Properties();

    static {
        Path file = Path.of("db.properties");
        if (Files.exists(file)) {
            try (InputStream input = Files.newInputStream(file)) {
                CONFIG.load(input);
            } catch (IOException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    private JdbcExampleConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String configuredUrl = CONFIG.getProperty(
                "db.url", CONFIG.getProperty("url",
                        "jdbc:mysql://localhost:3306/jdbc_examples"
                        + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"));
        String defaultExampleUrl = configuredUrl.replace("/bankdb", "/jdbc_examples");
        String url = System.getenv().getOrDefault("MYSQL_JDBC_URL", defaultExampleUrl);
        String user = System.getenv().getOrDefault(
                "MYSQL_JDBC_USER", CONFIG.getProperty(
                        "db.user", CONFIG.getProperty("user", "root")));
        String password = System.getenv().getOrDefault(
                "MYSQL_JDBC_PASSWORD", CONFIG.getProperty(
                        "db.password", CONFIG.getProperty("password", "")));
        return DriverManager.getConnection(url, user, password);
    }

    public static void printSqlException(SQLException e) {
        while (e != null) {
            System.out.println("SQL Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Error Message: " + e.getMessage());
            e = e.getNextException();
        }
    }
}
