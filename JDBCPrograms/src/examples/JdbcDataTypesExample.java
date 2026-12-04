package examples;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Demonstrates common JDBC SQL-to-Java data types and BLOB values. */
public class JdbcDataTypesExample {
    public static void main(String[] args) {
        String insertSql = """
                INSERT INTO products
                    (name, price, quantity, description, created_date,
                     updated_at, is_available, rating, char_code,
                     float_rating, image_data)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = JdbcExampleConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     insertSql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "Laptop");
            ps.setBigDecimal(2, new BigDecimal("45999.50")); // DECIMAL/NUMERIC
            ps.setLong(3, 12L);                               // BIGINT
            ps.setString(4, "A portable computer");           // TEXT
            ps.setDate(5, java.sql.Date.valueOf("2026-11-25"));
            ps.setTimestamp(6, java.sql.Timestamp.valueOf("2026-11-25 10:30:00"));
            ps.setBoolean(7, true);                           // BOOLEAN/BIT
            ps.setDouble(8, 4.5);                             // DOUBLE
            ps.setString(9, "NEW");                           // CHAR
            ps.setFloat(10, 4.25F);                          // FLOAT
            ps.setBytes(11, new byte[] { 1, 2, 3 });         // BLOB

            int inserted = ps.executeUpdate();
            System.out.println(inserted + " product inserted.");

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    System.out.println("Generated product_id: " + keys.getInt(1));
                }
            }

            try (PreparedStatement select = connection.prepareStatement(
                    "SELECT product_id, name, price, quantity, description, "
                    + "created_date, updated_at, is_available, rating, "
                    + "char_code, float_rating, image_data "
                    + "FROM products ORDER BY product_id DESC LIMIT 1");
                 ResultSet rs = select.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("product_id");
                    String name = rs.getString("name");
                    BigDecimal price = rs.getBigDecimal("price");
                    long quantity = rs.getLong("quantity");
                    String description = rs.getString("description");
                    java.sql.Date created = rs.getDate("created_date");
                    java.sql.Timestamp updated = rs.getTimestamp("updated_at");
                    boolean available = rs.getBoolean("is_available");
                    double rating = rs.getDouble("rating");
                    String charCode = rs.getString("char_code");
                    float floatRating = rs.getFloat("float_rating");
                    byte[] image = rs.getBytes("image_data");

                    System.out.println("ID=" + id + ", Name=" + name
                            + ", Price=" + price + ", Quantity=" + quantity
                            + ", Description=" + description + ", Created=" + created
                            + ", Updated=" + updated + ", Available=" + available
                            + ", Rating=" + rating + ", CHAR=" + charCode
                            + ", FLOAT=" + floatRating
                            + ", BLOB bytes=" + image.length);
                }
            }
        } catch (SQLException e) {
            JdbcExampleConnection.printSqlException(e);
        }
    }
}
