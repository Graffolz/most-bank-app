package training.bank;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Transfers {
    private final AccountDAO accounts;
    private final TransactionWithdraw debit;
    private final TransactionDeposit credit;

    public Transfers(AccountDAO accounts, TransactionWithdraw debit, TransactionDeposit credit) {
        this.accounts = accounts;
        this.debit = debit;
        this.credit = credit;
    }

    @Transactional
    public Account transfer(String owner, String from, String to, BigDecimal amount) {
        BigDecimal value = Money.amount(amount);
        if (from.equals(to)) throw new IllegalArgumentException("Choose a different destination");
        AccountWithdraw source = accounts.getClientWithdrawAccount(owner, from);
        Account target = accounts.destination(to);
        if (target.getBalance().add(value).precision() > 19) throw new IllegalArgumentException("Invalid amount");
        Account result = debit.execute(source, value);
        credit.execute(target, value);
        return result;
    }
}
