package miniproject.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO containing all account database operations. */
public class AccountDAO {
    private final Connection connection;

    public AccountDAO(Connection connection) {
        this.connection = connection;
    }

    public int createAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts "
                + "(account_holder, email, balance, account_type, created_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, account.getAccountHolder());
            ps.setString(2, account.getEmail());
            ps.setBigDecimal(3, account.getBalance());
            ps.setString(4, account.getAccountType());
            ps.setDate(5, account.getCreatedDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    account.setAccountId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Account was inserted but no account ID was returned.");
    }

    public Account findById(int accountId) throws SQLException {
        String sql = "SELECT account_id, account_holder, email, balance, "
                + "account_type, created_date FROM accounts WHERE account_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAccount(rs) : null;
            }
        }
    }

    public List<Account> getAllAccounts() throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT account_id, account_holder, email, balance, "
                + "account_type, created_date FROM accounts "
                + "ORDER BY account_id";
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            // ResultSetMetaData is demonstrated here for the tabular account view.
            ResultSetMetaData metadata = rs.getMetaData();
            int columnCount = metadata.getColumnCount();
            int[] widths = new int[columnCount];
            for (int i = 1; i <= widths.length; i++) {
                widths[i - 1] = Math.max(
                        metadata.getColumnLabel(i).length(), 4);
            }

            List<String[]> rows = new ArrayList<>();
            while (rs.next()) {
                String[] row = new String[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getString(i);
                    widths[i - 1] = Math.max(widths[i - 1],
                            row[i - 1] == null ? 4 : row[i - 1].length());
                }
                rows.add(row);
                accounts.add(mapAccount(rs));
            }

            System.out.println();
            StringBuilder header = new StringBuilder();
            StringBuilder divider = new StringBuilder();
            for (int i = 1; i <= columnCount; i++) {
                if (i > 1) {
                    header.append(" | ");
                    divider.append("-+-");
                }
                header.append(pad(metadata.getColumnLabel(i), widths[i - 1]));
                divider.append("-".repeat(widths[i - 1]));
            }
            System.out.println(header);
            System.out.println(divider);

            for (String[] values : rows) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < columnCount; i++) {
                    if (i > 0) line.append(" | ");
                    line.append(pad(values[i], widths[i]));
                }
                System.out.println(line);
            }
        }
        return accounts;
    }

    public void deposit(int accountId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        validateAmount(amount);
        boolean originalAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            if (findById(accountId) == null) {
                throw new SQLException("Invalid account ID: " + accountId);
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE account_id=?")) {
                ps.setBigDecimal(1, amount);
                ps.setInt(2, accountId);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Deposit failed for account " + accountId);
                }
            }
            new TransactionDAO(connection).logTransaction(
                    accountId, "CREDIT", amount, "Cash deposit");
            connection.commit();
            System.out.println("Deposit successful.");
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    public void withdraw(int accountId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        validateAmount(amount);
        boolean originalAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            Account account = findById(accountId);
            if (account == null) {
                throw new SQLException("Invalid account ID: " + accountId);
            }
            if (account.getBalance().compareTo(amount) < 0) {
                throw new InsufficientBalanceException(
                        "Insufficient balance. Available: " + account.getBalance());
            }

            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? "
                    + "WHERE account_id=? AND balance >= ?")) {
                ps.setBigDecimal(1, amount);
                ps.setInt(2, accountId);
                ps.setBigDecimal(3, amount);
                if (ps.executeUpdate() != 1) {
                    throw new InsufficientBalanceException(
                            "Withdrawal failed: insufficient balance.");
                }
            }
            new TransactionDAO(connection).logTransaction(
                    accountId, "DEBIT", amount, "Cash withdrawal");
            connection.commit();
            System.out.println("Withdrawal successful.");
        } catch (SQLException | InsufficientBalanceException e) {
            connection.rollback();
            if (e instanceof InsufficientBalanceException) {
                throw (InsufficientBalanceException) e;
            }
            throw (SQLException) e;
        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    public void transfer(int sourceId, int destinationId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        validateAmount(amount);
        if (sourceId == destinationId) {
            throw new SQLException("Source and destination accounts must be different.");
        }

        boolean originalAutoCommit = connection.getAutoCommit();
        Savepoint savepoint = null;
        connection.setAutoCommit(false);
        try {
            Account source = findById(sourceId);
            Account destination = findById(destinationId);
            if (source == null) {
                throw new SQLException("Invalid source account ID: " + sourceId);
            }
            if (destination == null) {
                throw new SQLException("Invalid destination account ID: " + destinationId);
            }
            if (source.getBalance().compareTo(amount) < 0) {
                throw new InsufficientBalanceException(
                        "Insufficient balance. Available: " + source.getBalance());
            }

            try (PreparedStatement debit = connection.prepareStatement(
                    "UPDATE accounts SET balance=balance-? "
                    + "WHERE account_id=? AND balance>=?");
                 PreparedStatement credit = connection.prepareStatement(
                         "UPDATE accounts SET balance=balance+? WHERE account_id=?")) {
                debit.setBigDecimal(1, amount);
                debit.setInt(2, sourceId);
                debit.setBigDecimal(3, amount);
                if (debit.executeUpdate() != 1) {
                    throw new SQLException("Debit failed for account " + sourceId);
                }
                savepoint = connection.setSavepoint("AfterTransferDebit");

                credit.setBigDecimal(1, amount);
                credit.setInt(2, destinationId);
                if (credit.executeUpdate() != 1) {
                    throw new SQLException("Credit failed for account " + destinationId);
                }

                TransactionDAO transactionDAO = new TransactionDAO(connection);
                transactionDAO.logTransaction(sourceId, "DEBIT", amount,
                        "Fund transfer to account " + destinationId);
                transactionDAO.logTransaction(destinationId, "CREDIT", amount,
                        "Fund transfer from account " + sourceId);
            }
            connection.commit();
            System.out.println("Fund transfer successful.");
        } catch (SQLException | InsufficientBalanceException e) {
            if (savepoint != null) {
                connection.rollback(savepoint);
            }
            connection.rollback();
            if (e instanceof InsufficientBalanceException) {
                throw (InsufficientBalanceException) e;
            }
            throw (SQLException) e;
        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    public int[] batchCreateAccounts(List<Account> accounts) throws SQLException {
        String sql = "INSERT INTO accounts "
                + "(account_holder, email, balance, account_type, created_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Account account : accounts) {
                ps.setString(1, account.getAccountHolder());
                ps.setString(2, account.getEmail());
                ps.setBigDecimal(3, account.getBalance());
                ps.setString(4, account.getAccountType());
                ps.setDate(5, account.getCreatedDate());
                ps.addBatch();
            }
            return ps.executeBatch();
        }
    }

    /** Bonus: updates balance by directly using an updatable ResultSet. */
    public boolean updateBalanceWithResultSet(int accountId, BigDecimal newBalance)
            throws SQLException {
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new SQLException("Balance cannot be negative.");
        }
        String sql = "SELECT account_id, balance FROM accounts WHERE account_id=?";
        try (PreparedStatement ps = connection.prepareStatement(
                sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                rs.updateBigDecimal("balance", newBalance);
                rs.updateRow();
                return true;
            }
        }
    }

    private void validateAmount(BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Amount must be greater than zero.");
        }
    }

    private Account mapAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setAccountHolder(rs.getString("account_holder"));
        account.setEmail(rs.getString("email"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setAccountType(rs.getString("account_type"));
        account.setCreatedDate(rs.getDate("created_date"));
        return account;
    }

    private String pad(String value, int width) {
        if (value == null) value = "null";
        if (value.length() >= width) return value;
        return value + " ".repeat(width - value.length());
    }
}
