package miniproject.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Console entry point for the Bank Account Management System. */
public class BankApp {
    private final Scanner scanner = new Scanner(System.in);
    private final Connection connection;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public BankApp(Connection connection) {
        this.connection = connection;
        this.accountDAO = new AccountDAO(connection);
        this.transactionDAO = new TransactionDAO(connection);
    }

    public static void main(String[] args) {
        try (Connection connection = DBConnection.getConnection()) {
            new BankApp(connection).run();
        } catch (SQLException e) {
            DBConnection.printSQLException(e);
        }
    }

    public void run() {
        while (true) {
            printMenu();
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> deposit();
                    case 3 -> withdraw();
                    case 4 -> fundTransfer();
                    case 5 -> viewAccountDetails();
                    case 6 -> viewAllAccounts();
                    case 7 -> miniStatement();
                    case 8 -> batchCreateAccounts();
                    case 9 -> {
                        System.out.println("Thank you for using the Bank Account System.");
                        return;
                    }
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (InsufficientBalanceException e) {
                System.out.println("Business Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database operation failed.");
                DBConnection.printSQLException(e);
            } catch (RuntimeException e) {
                System.out.println("Input error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n===== Bank Account Management System =====");
        System.out.println("1. Create New Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Fund Transfer");
        System.out.println("5. View Account Details");
        System.out.println("6. View All Accounts");
        System.out.println("7. Mini Statement");
        System.out.println("8. Batch Create Accounts");
        System.out.println("9. Exit");
    }

    private void createAccount()
            throws SQLException, InsufficientBalanceException {
        String holder = readLine("Account holder name: ");
        String email = readLine("Email: ");
        BigDecimal balance = readAmount("Opening balance: ");
        String type = readLine("Account type (Savings/Current): ");
        if (holder.isBlank() || email.isBlank()
                || (!type.equalsIgnoreCase("Savings")
                    && !type.equalsIgnoreCase("Current"))) {
            throw new SQLException("Name, email and a valid account type are required.");
        }

        Account account = new Account(
                holder.trim(), email.trim(), balance,
                type.substring(0, 1).toUpperCase() + type.substring(1).toLowerCase(),
                Date.valueOf(LocalDate.now()));
        int id = accountDAO.createAccount(account);
        System.out.println("Account created successfully. Account ID: " + id);
    }

    private void deposit()
            throws SQLException, InsufficientBalanceException {
        int id = readInt("Account ID: ");
        BigDecimal amount = readAmount("Deposit amount: ");
        accountDAO.deposit(id, amount);
    }

    private void withdraw()
            throws SQLException, InsufficientBalanceException {
        int id = readInt("Account ID: ");
        BigDecimal amount = readAmount("Withdrawal amount: ");
        accountDAO.withdraw(id, amount);
    }

    private void fundTransfer()
            throws SQLException, InsufficientBalanceException {
        int sourceId = readInt("Source account ID: ");
        int destinationId = readInt("Destination account ID: ");
        BigDecimal amount = readAmount("Transfer amount: ");
        accountDAO.transfer(sourceId, destinationId, amount);
    }

    private void viewAccountDetails() throws SQLException {
        int id = readInt("Account ID: ");
        Account account = accountDAO.findById(id);
        if (account == null) {
            System.out.println("No account found with ID " + id + ".");
        } else {
            System.out.println(account);
        }
    }

    private void viewAllAccounts() throws SQLException {
        List<Account> accounts = accountDAO.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
        }
    }

    private void miniStatement() throws SQLException {
        int id = readInt("Account ID: ");
        if (!transactionDAO.accountExists(id)) {
            System.out.println("No account found with ID " + id + ".");
            return;
        }

        List<TransactionRecord> records = transactionDAO.getMiniStatement(id);
        if (records.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.printf("%-8s %-8s %-12s %-22s %s%n",
                "Txn ID", "Type", "Amount", "Date", "Description");
        System.out.println("---------------------------------------------------------------");
        for (TransactionRecord record : records) {
            System.out.printf("%-8d %-8s %-12.2f %-22s %s%n",
                    record.getTxnId(),
                    record.getTxnType(),
                    record.getAmount(),
                    record.getTxnDate(),
                    record.getDescription());
        }
    }

    private void batchCreateAccounts()
            throws SQLException, InsufficientBalanceException {
        int count = readInt("How many accounts to create? ");
        if (count <= 0) {
            throw new SQLException("Batch size must be greater than zero.");
        }

        List<Account> accounts = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            System.out.println("Account " + i + ":");
            String holder = readLine("  Holder name: ");
            String email = readLine("  Email: ");
            BigDecimal balance = readAmount("  Opening balance: ");
            String type = readLine("  Type (Savings/Current): ");
            if (holder.isBlank() || email.isBlank()
                    || (!type.equalsIgnoreCase("Savings")
                        && !type.equalsIgnoreCase("Current"))) {
                throw new SQLException("Valid holder, email and account type are required.");
            }
            accounts.add(new Account(
                    holder.trim(), email.trim(), balance,
                    type.substring(0, 1).toUpperCase()
                            + type.substring(1).toLowerCase(),
                    Date.valueOf(LocalDate.now())));
        }

        int[] results = accountDAO.batchCreateAccounts(accounts);
        System.out.println("Batch submitted " + results.length
                + " account statements.");
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Please enter a whole number.");
        }
    }

    private BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            BigDecimal amount = new BigDecimal(input);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Amount must be greater than zero.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new RuntimeException("Please enter a valid decimal amount.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
