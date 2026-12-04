package miniproject.bank;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Centralized MySQL connection configuration for the bank project. */
public final class DBConnection {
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

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault(
                "MYSQL_JDBC_URL", CONFIG.getProperty("db.url",
                        CONFIG.getProperty("url",
                                "jdbc:mysql://localhost:3306/bankdb"
                                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC")));
        String user = System.getenv().getOrDefault(
                "MYSQL_JDBC_USER", CONFIG.getProperty(
                        "db.user", CONFIG.getProperty("user", "root")));
        String password = System.getenv().getOrDefault(
                "MYSQL_JDBC_PASSWORD", CONFIG.getProperty(
                        "db.password", CONFIG.getProperty("password", "")));
        return DriverManager.getConnection(url, user, password);
    }

    public static void printSQLException(SQLException e) {
        SQLException current = e;
        while (current != null) {
            System.out.println("SQL Error Code: " + current.getErrorCode());
            System.out.println("SQL State: " + current.getSQLState());
            System.out.println("SQL Error Message: " + current.getMessage());
            current = current.getNextException();
        }
    }
}
