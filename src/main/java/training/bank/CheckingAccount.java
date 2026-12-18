package training.bank;

import java.math.BigDecimal;

public final class CheckingAccount extends AccountWithdraw {
    public CheckingAccount(String id, String owner, BigDecimal balance) {
        super(id, owner, AccountType.CHECKING, balance);
    }
}
