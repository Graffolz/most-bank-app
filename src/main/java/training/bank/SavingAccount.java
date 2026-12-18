package training.bank;

import java.math.BigDecimal;

public final class SavingAccount extends AccountWithdraw {
    public SavingAccount(String id, String owner, BigDecimal balance) {
        super(id, owner, AccountType.SAVING, balance);
    }
}
