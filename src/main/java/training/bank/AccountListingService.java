package training.bank;

import java.util.List;
import java.util.NoSuchElementException;

public interface AccountListingService {
    List<Account> getClientAccounts(String clientID);

    default Account getClientAccount(String clientID, String accountID) {
        return getClientAccounts(clientID).stream().filter(a -> a.getId().equals(accountID))
                .findFirst().orElseThrow(() -> new NoSuchElementException("Account not found"));
    }

    default AccountWithdraw getClientWithdrawAccount(String clientID, String accountID) {
        if (getClientAccount(clientID, accountID) instanceof AccountWithdraw a) return a;
        throw new IllegalArgumentException("Withdrawal from a fixed account is not allowed");
    }

    default List<Account> getClientAccountsByType(String clientID, AccountType type) {
        return getClientAccounts(clientID).stream().filter(a -> a.getAccountType() == type).toList();
    }
}
