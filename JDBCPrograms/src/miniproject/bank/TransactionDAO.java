package miniproject.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Database operations for transaction history. */
public class TransactionDAO {
    private final Connection connection;

    public TransactionDAO(Connection connection) {
        this.connection = connection;
    }

    public void logTransaction(int accountId, String type, BigDecimal amount,
                               String description) throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(account_id, txn_type, amount, description) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }

    public List<TransactionRecord> getMiniStatement(int accountId) throws SQLException {
        List<TransactionRecord> records = new ArrayList<>();
        String sql = "SELECT txn_id, account_id, txn_type, amount, txn_date, description "
                + "FROM transactions WHERE account_id=? "
                + "ORDER BY txn_date DESC, txn_id DESC LIMIT 5";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TransactionRecord record = new TransactionRecord();
                    record.setTxnId(rs.getInt("txn_id"));
                    record.setAccountId(rs.getInt("account_id"));
                    record.setTxnType(rs.getString("txn_type"));
                    record.setAmount(rs.getBigDecimal("amount"));
                    record.setTxnDate(rs.getTimestamp("txn_date"));
                    record.setDescription(rs.getString("description"));
                    records.add(record);
                }
            }
        }
        return records;
    }

    public boolean accountExists(int accountId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM accounts WHERE account_id=?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void createSampleStatementTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS transaction_history_status "
                    + "(id INT PRIMARY KEY AUTO_INCREMENT, status VARCHAR(100))");
        }
    }
}
