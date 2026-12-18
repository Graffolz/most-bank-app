package training.bank;

public class TransactionWithdrawCLI {
    private final TransactionWithdraw operation;
    private final WithdrawDepositOperationCLIUI input;
    private final AccountListingService listing;

    public TransactionWithdrawCLI(TransactionWithdraw operation, WithdrawDepositOperationCLIUI input,
            AccountListingService listing) {
        this.operation = operation;
        this.input = input;
        this.listing = listing;
    }

    public void withdrawMoney(String owner) {
        var account = listing.getClientWithdrawAccount(owner, input.requestClientAccountNumber());
        System.out.println("Success " + operation.execute(account, input.requestClientAmount()));
    }
}
