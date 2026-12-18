package training.bank;

import java.math.BigDecimal;

public abstract class AccountDeposit extends Account {
    protected AccountDeposit(String id, String owner, AccountType type, BigDecimal balance) {
        super(id, owner, type, balance);
    }
}
