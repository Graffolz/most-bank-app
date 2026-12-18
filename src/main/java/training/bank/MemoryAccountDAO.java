package training.bank;

import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryAccountDAO implements AccountDAO {
    private long sequence;
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public long nextNumber() { return ++sequence; }

    public void createNewAccount(Account a) {
        if (accounts.putIfAbsent(a.getId(), a) != null) throw new IllegalStateException("Duplicate account");
    }

    public List<Account> getClientAccounts(String clientID) {
        return accounts.values().stream().filter(a -> a.getClientID().equals(clientID)).toList();
    }

    public Account destination(String accountID) {
        Account a = accounts.get(accountID);
        if (a == null) throw new NoSuchElementException("Account not found");
        return a;
    }

    public void updateAccount(Account before, Account after) {
        if (!accounts.replace(before.getId(), before, after)) throw new IllegalStateException("Account changed");
    }

    public void deleteAccount(Account account) {
        if (!accounts.remove(account.getId(), account)) throw new IllegalStateException("Account changed");
    }
}
