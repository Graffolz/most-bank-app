package training.bank;

import java.math.BigDecimal;

public abstract class AccountWithdraw extends Account {
    protected AccountWithdraw(String id, String owner, AccountType type, BigDecimal balance) {
        super(id, owner, type, balance);
    }
}
