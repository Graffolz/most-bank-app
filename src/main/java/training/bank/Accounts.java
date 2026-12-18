package training.bank;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@ConditionalOnWebApplication
@RequestMapping("/accounts")
@SecurityRequirement(name = "bearer")
public class Accounts {
    private final AccountListingService listing;
    private final BankCore core;
    private final TransactionDeposit deposits;
    private final TransactionWithdraw withdrawals;
    private final TransactionDAO history;
    private final Transfers transfers;

    public Accounts(AccountListingService listing, BankCore core, TransactionDeposit deposits,
                    TransactionWithdraw withdrawals, TransactionDAO history, Transfers transfers) {
        this.listing = listing;
        this.core = core;
        this.deposits = deposits;
        this.withdrawals = withdrawals;
        this.history = history;
        this.transfers = transfers;
    }

    public record NewAccount(AccountType type) {}
    public record Amount(BigDecimal amount) {}
    public record Transfer(String destination_account_id, BigDecimal amount) {}
    public record Details(String id, AccountType type, BigDecimal balance) {
        static Details of(Account a) { return new Details(a.getId(), a.getAccountType(), a.getBalance()); }
    }

    private String owner(Principal user) { return "web:" + user.getName(); }

    private String number(String id) {
        if (id == null || !id.matches("001[0-9]{6}|[1-9][0-9]{0,5}")) {
            throw new IllegalArgumentException("Invalid account ID");
        }
        return id.length() == 9 ? id : String.format(java.util.Locale.ROOT, "001%06d", Integer.parseInt(id));
    }

    @GetMapping
    public List<Details> list(Principal user) {
        return listing.getClientAccounts(owner(user)).stream().map(Details::of).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Details create(Principal user, @RequestBody NewAccount data) {
        return Details.of(core.createNewAccount(data.type(), owner(user)));
    }

    @GetMapping("/{id}")
    public Details one(Principal user, @PathVariable String id) {
        return Details.of(listing.getClientAccount(owner(user), number(id)));
    }

    @DeleteMapping("/{id}")
    public Map<String,String> delete(Principal user, @PathVariable String id) {
        core.delete(owner(user), number(id));
        return Map.of("message","Account " + id + " deleted");
    }

    @PostMapping("/{id}/deposit")
    public Details deposit(Principal user, @PathVariable String id, @RequestBody Amount data) {
        var a = listing.getClientAccount(owner(user), number(id));
        return Details.of(deposits.execute(a, data.amount()));
    }

    @PostMapping("/{id}/withdraw")
    public Details withdraw(Principal user, @PathVariable String id, @RequestBody Amount data) {
        var a = listing.getClientWithdrawAccount(owner(user), number(id));
        return Details.of(withdrawals.execute(a, data.amount()));
    }

    @PostMapping("/{id}/transfer")
    public Details transfer(Principal user, @PathVariable String id, @RequestBody Transfer data) {
        return Details.of(transfers.transfer(owner(user), number(id), number(data.destination_account_id()), data.amount()));
    }

    @GetMapping("/{id}/transactions")
    public List<Transaction> history(Principal user, @PathVariable String id) {
        return history.getTransactions(listing.getClientAccount(owner(user), number(id)).getId());
    }
}
