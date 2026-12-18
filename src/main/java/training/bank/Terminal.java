package training.bank;

import java.util.NoSuchElementException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"memory", "jdbc"})
public class Terminal {
    @Bean MyCLI input() { return new MyCLI(); }

    @Bean AccountBasicCLI basic(MyCLI ui, BankCore core, AccountListingService listing) {
        return new AccountBasicCLI(ui, core, listing);
    }

    @Bean TransactionDepositCLI deposit(TransactionDeposit action, MyCLI ui, AccountListingService listing) {
        return new TransactionDepositCLI(action, ui, listing);
    }

    @Bean TransactionWithdrawCLI withdraw(TransactionWithdraw action, MyCLI ui, AccountListingService listing) {
        return new TransactionWithdrawCLI(action, ui, listing);
    }

    @Bean CommandLineRunner console(MyCLI ui, AccountBasicCLI basic, TransactionDepositCLI deposit,
            TransactionWithdrawCLI withdraw, Transfers transfers, TransactionDAO history, AccountDAO accounts) {
        return args -> {
            String owner = "1";
            String menu = "1 List | 2 Create | 3 Deposit | 4 Withdraw | 5 Transfer | 6 Help | 7 Exit | 8 History";
            System.out.println(menu);
            var input = ui.getScanner();
            while (input.hasNextLine()) {
                try {
                    switch (input.nextLine().strip()) {
                        case "1" -> basic.getAccounts(owner);
                        case "2" -> basic.createAccountRequest(owner);
                        case "3" -> deposit.depositMoney(owner);
                        case "4" -> withdraw.withdrawMoney(owner);
                        case "5" -> System.out.println("Success " + transfers.transfer(owner,
                                ui.requestClientAccountNumber(), ui.requestClientAccountNumber(), ui.requestClientAmount()));
                        case "6" -> System.out.println(menu);
                        case "7" -> { return; }
                        case "8" -> {
                            var account = accounts.getClientAccount(owner, ui.requestClientAccountNumber());
                            history.getTransactions(account.getId()).forEach(System.out::println);
                        }
                        default -> System.out.println("Unknown command");
                    }
                } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException ex) {
                    System.out.println("Operation failed. " + ex.getMessage());
                }
            }
        };
    }
}
