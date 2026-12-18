package training.bank;

import java.math.BigDecimal;

public interface AccountDepositService {
    Account deposit(BigDecimal amount, Account account);
}
