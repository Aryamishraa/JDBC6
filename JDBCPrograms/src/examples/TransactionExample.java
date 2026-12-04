package examples;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;

/** Demonstrates commit, rollback and partial rollback with bank accounts. */
public class TransactionExample {
    public static void main(String[] args) {
        try (Connection connection = JdbcExampleConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                createBankAccounts(connection);

                BigDecimal amount = new BigDecimal("5000.00");
                transfer(connection, 1, 2, amount);

                Savepoint savepoint = connection.setSavepoint("AfterDebit");
                System.out.println("Savepoint created: " + savepoint.getSavepointName());

                // A second operation demonstrates partial rollback.
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE accounts SET balance = balance + ? WHERE account_id = ?")) {
                    update.setBigDecimal(1, new BigDecimal("10.00"));
                    update.setInt(2, 999); // Deliberate: no account matches.
                    update.executeUpdate();
                }

                connection.rollback(savepoint);
                System.out.println("Partial rollback to savepoint completed.");
                connection.commit();
                System.out.println("Transaction committed.");
            } catch (SQLException e) {
                // This example also documents partial rollback; full rollback is safe.
                connection.rollback();
                System.out.println("Transaction fully rolled back.");
                JdbcExampleConnection.printSqlException(e);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            JdbcExampleConnection.printSqlException(e);
        }
    }

    private static void createBankAccounts(Connection connection) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT IGNORE INTO accounts "
                + "(account_id, account_holder, email, balance, account_type, created_date) "
                + "VALUES (1, 'Account One', 'one@example.com', 10000.00, 'Savings', CURRENT_DATE), "
                + "(2, 'Account Two', 'two@example.com', 5000.00, 'Savings', CURRENT_DATE)")) {
            ps.executeUpdate();
        }
    }

    private static void transfer(Connection connection, int debitId, int creditId,
                                 BigDecimal amount) throws SQLException {
        try (PreparedStatement debit = connection.prepareStatement(
                "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_id = ? AND balance >= ?");
             PreparedStatement credit = connection.prepareStatement(
                     "UPDATE accounts SET balance = balance + ? WHERE account_id = ?")) {
            debit.setBigDecimal(1, amount);
            debit.setInt(2, debitId);
            debit.setBigDecimal(3, amount);
            if (debit.executeUpdate() != 1) {
                throw new SQLException("Insufficient balance or invalid debit account.");
            }

            credit.setBigDecimal(1, amount);
            credit.setInt(2, creditId);
            if (credit.executeUpdate() != 1) {
                throw new SQLException("Invalid credit account.");
            }
        }

        try (PreparedStatement balance = connection.prepareStatement(
                "SELECT account_id, balance FROM accounts "
                + "WHERE account_id IN (?, ?) ORDER BY account_id");
             PreparedStatement ignore = balance) {
            ignore.setInt(1, debitId);
            ignore.setInt(2, creditId);
            try (ResultSet rs = ignore.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Account " + rs.getInt("account_id")
                            + " balance: " + rs.getBigDecimal("balance"));
                }
            }
        }
    }
}
