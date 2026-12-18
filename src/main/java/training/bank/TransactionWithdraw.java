package training.bank;

import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionWithdraw {
    private final AccountWithdrawService service;
    private final TransactionDAO history;

    public TransactionWithdraw(AccountWithdrawService service, TransactionDAO history) {
        this.service = service;
        this.history = history;
    }

    @Transactional
    public Account execute(AccountWithdraw account, BigDecimal amount) {
        Account result = service.withdraw(amount, account);
        history.addTransaction(new Transaction(account.getId(), "WITHDRAW", amount.setScale(2), Instant.now()));
        return result;
    }
}
