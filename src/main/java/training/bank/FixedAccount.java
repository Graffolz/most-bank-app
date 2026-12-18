package training.bank;

import java.math.BigDecimal;

public final class FixedAccount extends AccountDeposit {
    public FixedAccount(String id, String owner, BigDecimal balance) {
        super(id, owner, AccountType.FIXED, balance);
    }
}
