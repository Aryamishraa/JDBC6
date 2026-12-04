# JDBCPrograms

This project contains beginner-friendly examples for advanced JDBC topics and a
console-based Bank Account Management System using pure JDBC.

## Folder layout

```text
JDBCPrograms/
├── Lib/
├── sql/
│   ├── schema.sql
│   └── examples_schema.sql
├── src/
│   ├── examples/
│   └── miniproject/bank/
├── .classpath
├── .project
└── README.md
```

Compiled classes in `bin/` and `db.properties` are intentionally excluded from
Git. Create `JDBCPrograms/db.properties` locally with your own MySQL settings:

```properties
db.url=jdbc:mysql://localhost:3306/bankdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=your-mysql-username
db.password=your-local-password
```

Never commit real credentials. You can also configure `MYSQL_JDBC_URL`,
`MYSQL_JDBC_USER`, and `MYSQL_JDBC_PASSWORD` as environment variables.

## Database setup

1. Open MySQL Workbench.
2. Run `JDBCPrograms/sql/examples_schema.sql`.
3. Run `JDBCPrograms/sql/schema.sql`.
4. Update `db.properties` if MySQL is not using `localhost:3306` or `root`.

Environment-variable alternative:

```bash
export MYSQL_JDBC_USER=root
export MYSQL_JDBC_PASSWORD='your-local-password'
export MYSQL_JDBC_URL='jdbc:mysql://localhost:3306/bankdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
```

## Compile

From the `JDBCPrograms` project folder:

```bash
javac -cp "Lib/mysql-connector-j-26.10.0.jar" -d bin \
  $(find src -name '*.java')
```

On macOS/Linux, shell command substitution is supported. In VS Code, add the JAR
to **Java: Configure Classpath** or place it in `Lib/` and use the included JAR.

## Run examples

Run each command from the project root:

```bash
java -cp "bin:Lib/mysql-connector-j-26.10.0.jar" examples.JdbcDataTypesExample
java -cp "bin:Lib/mysql-connector-j-26.10.0.jar" examples.ExecutingQueriesExample
java -cp "bin:Lib/mysql-connector-j-26.10.0.jar" examples.UpdatableResultSetExample
java -cp "bin:Lib/mysql-connector-j-26.10.0.jar" examples.ExceptionHandlingExample
java -cp "bin:Lib/mysql-connector-j-26.10.0.jar" examples.TransactionExample
java -cp "bin:Lib/mysql-connector-j-26.10.0.jar" examples.BatchAndDaoExample
```

The updatable example requires an existing student with `id=101` for the update
demonstration. It also demonstrates insert and row-3 deletion.

## Run the bank application

```bash
java -cp "bin:Lib/mysql-connector-j-26.10.0.jar" miniproject.bank.BankApp
```

## Sample output

```text
===== Bank Account Management System =====
1. Create New Account
2. Deposit Money
3. Withdraw Money
4. Fund Transfer
5. View Account Details
6. View All Accounts
7. Mini Statement
8. Batch Create Accounts
9. Exit
Enter choice: 1
Account holder name: Ravi Kumar
Email: ravi@example.com
Opening balance: 5000
Account type (Savings/Current): Savings
Account created successfully. Account ID: 1

Enter choice: 3
Account ID: 1
Withdrawal amount: 6000
Business Error: Insufficient balance. Available: 5000.00

Enter choice: 4
Source account ID: 1
Destination account ID: 999
Transfer amount: 100
Database operation failed.
SQL Error Code: 0
SQL State: null
SQL Error Message: Invalid destination account ID: 999
```

Additional sample cases:

```text
# Deposit
Enter choice: 2
Account ID: 1
Deposit amount: 1500
Deposit successful.

# Withdrawal
Enter choice: 3
Account ID: 1
Withdrawal amount: -100
Input error: Amount must be greater than zero.

# View account
Enter choice: 5
Account ID: 1
Account ID: 1, Holder: Ravi Kumar, Email: ravi@example.com,
Balance: 6500.00, Type: Savings, Created: 2026-12-04

# All accounts
Enter choice: 6
account_id | account_holder | email           | balance | account_type | created_date
-----------+----------------+-----------------+---------+--------------+-------------
1          | Ravi Kumar     | ravi@example.com| 6500.00 | Savings      | 2026-12-04

# Mini statement
Enter choice: 7
Account ID: 1
Txn ID  Type     Amount       Date                  Description
2       DEBIT    500.00       2026-12-04 12:30:00  Cash withdrawal

# Batch create
Enter choice: 8
How many accounts to create? 2
Batch submitted 2 account statements.

# Transfer rollback
Enter choice: 4
Source account ID: 1
Destination account ID: 999
Transfer amount: 100
Database operation failed.
SQL State: 00000
SQL Error Message: Invalid destination account ID: 999
```
