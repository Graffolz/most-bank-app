package training.bank;

public class AccountBasicCLI {
    private final CreateAccountOperationUI input;
    private final BankCore bank;
    private final AccountListingService listing;

    public AccountBasicCLI(CreateAccountOperationUI input, BankCore bank, AccountListingService listing) {
        this.input = input;
        this.bank = bank;
        this.listing = listing;
    }

    public void createAccountRequest(String clientID) {
        Account account = bank.createNewAccount(input.requestAccountType(), clientID);
        System.out.println("Created " + account);
    }

    public void getAccounts(String clientID) {
        var accounts = listing.getClientAccounts(clientID);
        if (accounts.isEmpty()) System.out.println("No accounts");
        accounts.forEach(System.out::println);
    }
}
