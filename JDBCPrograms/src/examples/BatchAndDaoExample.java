package examples;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Demonstrates addBatch/executeBatch and StudentDAO operations. */
public class BatchAndDaoExample {
    public static void main(String[] args) {
        try (Connection connection = JdbcExampleConnection.getConnection()) {
            StudentDAO dao = new StudentDAO(connection);

            String[] names = { "Alice", "Bob", "Charlie" };
            String[] emails = { "alice@example.com", "bob@example.com", "charlie@example.com" };
            int[] ages = { 20, 22, 21 };

            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO students (name, email, age, course, marks) "
                    + "VALUES (?, ?, ?, ?, ?)")) {
                for (int i = 0; i < names.length; i++) {
                    ps.setString(1, names[i]);
                    ps.setString(2, emails[i]);
                    ps.setInt(3, ages[i]);
                    ps.setString(4, "Java");
                    ps.setDouble(5, 85.0 + i);
                    ps.addBatch();
                }
                int[] results = ps.executeBatch();
                System.out.println("Batch inserted " + results.length + " statements.");
            }

            dao.addStudent(new Student(
                    "David", "david@example.com", 23, "Java", 92.5));
            Student david = null;
            for (Student student : dao.getAllStudents()) {
                if ("david@example.com".equals(student.getEmail())) {
                    david = dao.findById(student.getId());
                    break;
                }
            }
            if (david != null) {
                david.setMarks(94.0);
                System.out.println("DAO updated rows: " + dao.updateStudent(david));
                System.out.println("DAO deleted rows: "
                        + dao.deleteStudent(david.getId()));
            }

            System.out.println("Students remaining after DAO delete:");
            for (Student student : dao.getAllStudents()) {
                System.out.println(student);
            }

            System.out.println("DAO add/find/update/delete demonstration complete.");
        } catch (SQLException e) {
            JdbcExampleConnection.printSqlException(e);
        }
    }

}
