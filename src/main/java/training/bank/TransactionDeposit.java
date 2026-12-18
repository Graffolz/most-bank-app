package training.bank;

import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionDeposit {
    private final AccountDepositService service;
    private final TransactionDAO history;

    public TransactionDeposit(AccountDepositService service, TransactionDAO history) {
        this.service = service;
        this.history = history;
    }

    @Transactional
    public Account execute(Account account, BigDecimal amount) {
        Account result = service.deposit(amount, account);
        history.addTransaction(new Transaction(account.getId(), "DEPOSIT", amount.setScale(2), Instant.now()));
        return result;
    }
}
