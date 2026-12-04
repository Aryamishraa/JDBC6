package miniproject.bank;

import java.math.BigDecimal;
import java.sql.Date;

/** Bank account model. */
public class Account {
    private int accountId;
    private String accountHolder;
    private String email;
    private BigDecimal balance;
    private String accountType;
    private Date createdDate;

    public Account() {
    }

    public Account(String accountHolder, String email, BigDecimal balance,
                   String accountType, Date createdDate) {
        this.accountHolder = accountHolder;
        this.email = email;
        this.balance = balance;
        this.accountType = accountType;
        this.createdDate = createdDate;
    }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    public String getAccountHolder() { return accountHolder; }
    public void setAccountHolder(String accountHolder) { this.accountHolder = accountHolder; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }

    @Override
    public String toString() {
        return "Account ID: " + accountId
                + ", Holder: " + accountHolder
                + ", Email: " + email
                + ", Balance: " + balance
                + ", Type: " + accountType
                + ", Created: " + createdDate;
    }
}
