package training.bank;

public interface AccountDAO extends AccountListingService {
    long nextNumber();
    void createNewAccount(Account account);
    void updateAccount(Account before, Account after);
    void deleteAccount(Account account);
    Account destination(String accountID);
}
