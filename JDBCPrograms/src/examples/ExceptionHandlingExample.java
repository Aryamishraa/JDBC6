package examples;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLWarning;

/** Demonstrates SQLException details, chained exceptions and SQLWarning handling. */
public class ExceptionHandlingExample {
    public static void main(String[] args) {
        try (Connection connection = JdbcExampleConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     "INSERT INTO students (name, email, age, course, marks) "
                     + "VALUES (?, ?, ?, ?, ?)")) {

            ps.setString(1, "Warning Student");
            ps.setString(2, "warning.student@example.com");
            ps.setInt(3, 20);
            ps.setString(4, "JDBC");
            ps.setDouble(5, 90.0);

            try {
                ps.executeUpdate();
            } catch (SQLException e) {
                JdbcExampleConnection.printSqlException(e);

                SQLException next = e;
                while (next.getNextException() != null) {
                    next = next.getNextException();
                    System.out.println("Chained: " + next.getMessage());
                }
            }

            SQLWarning warning = ps.getWarnings();
            while (warning != null) {
                System.out.println("SQL Warning: " + warning.getMessage());
                System.out.println("Warning SQL State: " + warning.getSQLState());
                System.out.println("Warning Error Code: " + warning.getErrorCode());
                warning = warning.getNextWarning();
            }
            ps.clearWarnings();
            System.out.println("Warnings cleared.");
        } catch (SQLException e) {
            JdbcExampleConnection.printSqlException(e);
        }
    }
}
