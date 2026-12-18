package training.bank;

public class TransactionDepositCLI {
    private final TransactionDeposit operation;
    private final WithdrawDepositOperationCLIUI input;
    private final AccountListingService listing;

    public TransactionDepositCLI(TransactionDeposit operation, WithdrawDepositOperationCLIUI input,
            AccountListingService listing) {
        this.operation = operation;
        this.input = input;
        this.listing = listing;
    }

    public void depositMoney(String owner) {
        var account = listing.getClientAccount(owner, input.requestClientAccountNumber());
        System.out.println("Success " + operation.execute(account, input.requestClientAmount()));
    }
}
