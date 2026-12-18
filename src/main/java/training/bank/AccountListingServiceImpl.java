package training.bank;

import java.util.List;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class AccountListingServiceImpl implements AccountListingService {
    private final AccountDAO accounts;

    public AccountListingServiceImpl(AccountDAO accounts) { this.accounts = accounts; }
    public List<Account> getClientAccounts(String clientID) { return accounts.getClientAccounts(clientID); }
    public Account getClientAccount(String clientID, String id) { return accounts.getClientAccount(clientID, id); }
}
