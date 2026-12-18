package training.bank;

public interface AccountCreationService {
    Account create(AccountType type, long bankID, String clientID, long accountID);
}
