package training.bank;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Account {
    private final String id;
    private final String clientID;
    private final AccountType accountType;
    private final BigDecimal balance;

    protected Account(String id, String clientID, AccountType type, BigDecimal balance) {
        this.id = Objects.requireNonNull(id);
        this.clientID = Objects.requireNonNull(clientID);
        this.accountType = Objects.requireNonNull(type);
        this.balance = balance.setScale(2);
        if (balance.signum() < 0 || this.balance.precision() > 19) {
            throw new IllegalArgumentException("Invalid balance");
        }
    }

    static Account of(AccountType type, String id, String clientID, BigDecimal balance) {
        return switch (type) {
            case CHECKING -> new CheckingAccount(id, clientID, balance);
            case SAVING -> new SavingAccount(id, clientID, balance);
            case FIXED -> new FixedAccount(id, clientID, balance);
        };
    }

    Account withBalance(BigDecimal value) { return of(accountType, id, clientID, value); }
    public String getId() { return id; }
    public String getClientID() { return clientID; }
    public AccountType getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public boolean isWithdrawAllowed() { return this instanceof AccountWithdraw; }

    @Override public String toString() { return id + " " + accountType + " " + balance; }
}
