package training.bank;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class AccountDepositServiceImpl implements AccountDepositService {
    private final AccountDAO accounts;

    public AccountDepositServiceImpl(AccountDAO accounts) { this.accounts = accounts; }

    public Account deposit(BigDecimal amount, Account before) {
        Account updated = before.withBalance(before.getBalance().add(Money.amount(amount)));
        accounts.updateAccount(before, updated);
        return updated;
    }
}
