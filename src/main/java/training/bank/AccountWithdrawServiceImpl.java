package training.bank;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class AccountWithdrawServiceImpl implements AccountWithdrawService {
    private final AccountDAO accounts;

    public AccountWithdrawServiceImpl(AccountDAO accounts) { this.accounts = accounts; }

    public Account withdraw(BigDecimal amount, AccountWithdraw before) {
        BigDecimal value = Money.amount(amount);
        if (before.getBalance().compareTo(value) < 0) throw new IllegalArgumentException("Insufficient funds");
        Account updated = before.withBalance(before.getBalance().subtract(value));
        accounts.updateAccount(before, updated);
        return updated;
    }
}
