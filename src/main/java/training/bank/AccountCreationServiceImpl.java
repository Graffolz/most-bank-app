package training.bank;

import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class AccountCreationServiceImpl implements AccountCreationService {
    private final AccountDAO accounts;

    public AccountCreationServiceImpl(AccountDAO accounts) { this.accounts = accounts; }

    @Override
    public Account create(AccountType type, long bankID, String clientID, long accountID) {
        if (accountID < 1 || accountID > 999999) throw new IllegalStateException("Account limit reached");
        String number = String.format(Locale.ROOT, "%03d%06d", bankID, accountID);
        Account account = Account.of(type, number, clientID, BigDecimal.ZERO);
        accounts.createNewAccount(account);
        return account;
    }
}
