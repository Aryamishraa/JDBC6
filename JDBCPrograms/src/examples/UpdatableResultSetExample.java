package examples;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Demonstrates updating, inserting and deleting through an updatable ResultSet. */
public class UpdatableResultSetExample {
    public static void main(String[] args) {
        try (Connection connection = JdbcExampleConnection.getConnection();
             Statement statement = connection.createStatement(
                     ResultSet.TYPE_SCROLL_INSENSITIVE,
                     ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = statement.executeQuery(
                     "SELECT id, name, email, age, course, marks FROM students")) {

            // Update a matching student by ID.
            boolean found = false;
            while (rs.next()) {
                if (rs.getInt("id") == 101) {
                    rs.updateDouble("marks", 95.5);
                    rs.updateRow();
                    found = true;
                    System.out.println("Updated marks for student ID 101.");
                    break;
                }
            }
            if (!found) {
                System.out.println("Student ID 101 was not found.");
            }

            // Insert a new student through the ResultSet.
            rs.moveToInsertRow();
            rs.updateString("name", "New Student");
            rs.updateString("email", "new.student@example.com");
            rs.updateInt("age", 20);
            rs.updateString("course", "Java");
            rs.updateDouble("marks", 88.0);
            rs.insertRow();
            rs.moveToCurrentRow();
            System.out.println("Inserted a new student through an updatable ResultSet.");

            // Move to a third row and delete it if it exists.
            if (rs.absolute(3)) {
                System.out.println("Deleting row 3: " + rs.getString("name"));
                rs.deleteRow();
            }
        } catch (SQLException e) {
            JdbcExampleConnection.printSqlException(e);
        }
    }
}
