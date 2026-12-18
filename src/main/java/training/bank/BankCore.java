package training.bank;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankCore {
    private final AccountCreationService creator;
    private final AccountDAO accounts;

    public BankCore(AccountCreationService creator, AccountDAO accounts) {
        this.creator = creator;
        this.accounts = accounts;
    }

    @Transactional
    public Account createNewAccount(AccountType type, String clientID) {
        if (type == null) throw new IllegalArgumentException("Account type required");
        return creator.create(type, 1, clientID, accounts.nextNumber());
    }

    @Transactional
    public void delete(String owner, String id) {
        Account account = accounts.getClientAccount(owner, id);
        if (account.getBalance().signum() != 0) throw new IllegalStateException("Account is not empty");
        accounts.deleteAccount(account);
    }
}
