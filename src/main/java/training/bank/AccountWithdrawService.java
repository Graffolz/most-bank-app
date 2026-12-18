package training.bank;

import java.math.BigDecimal;

public interface AccountWithdrawService {
    Account withdraw(BigDecimal amount, AccountWithdraw account);
}
