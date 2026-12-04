package examples;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

/** Demonstrates executeQuery, executeUpdate and execute. */
public class ExecutingQueriesExample {
    public static void main(String[] args) {
        try (Connection connection = JdbcExampleConnection.getConnection();
             Statement statement = connection.createStatement()) {

            int created = statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS jdbc_status "
                    + "(id INT PRIMARY KEY AUTO_INCREMENT, message VARCHAR(100))");
            System.out.println("DDL execution completed. Update count: " + created);

            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO jdbc_status (message) VALUES (?)")) {
                insert.setString(1, "JDBC executeUpdate example");
                System.out.println("INSERT affected: " + insert.executeUpdate());
            }

            int updated = statement.executeUpdate(
                    "UPDATE jdbc_status SET message='Updated by executeUpdate'");
            System.out.println("UPDATE affected: " + updated);

            try (PreparedStatement select = connection.prepareStatement(
                    "SELECT id, message FROM jdbc_status");
                 ResultSet rs = select.executeQuery()) {
                ResultSetMetaData metadata = rs.getMetaData();
                while (rs.next()) {
                    StringBuilder row = new StringBuilder();
                    for (int i = 1; i <= metadata.getColumnCount(); i++) {
                        if (i > 1) row.append(" | ");
                        row.append(rs.getString(i));
                    }
                    System.out.println(row);
                }
            }

            boolean hasResultSet = statement.execute("SELECT id, message FROM jdbc_status");
            if (hasResultSet) {
                try (ResultSet rs = statement.getResultSet()) {
                    while (rs.next()) {
                        System.out.println("execute(): " + rs.getInt("id")
                                + " " + rs.getString("message"));
                    }
                }
            } else {
                System.out.println("execute() update count: " + statement.getUpdateCount());
            }

            int deleted = statement.executeUpdate("DELETE FROM jdbc_status");
            System.out.println("DELETE affected: " + deleted);
        } catch (SQLException e) {
            JdbcExampleConnection.printSqlException(e);
        }
    }
}
