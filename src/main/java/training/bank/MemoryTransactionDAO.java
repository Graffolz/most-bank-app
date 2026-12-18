package training.bank;

import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryTransactionDAO implements TransactionDAO {
    private final List<Transaction> entries = new ArrayList<>();
    public void addTransaction(Transaction t) { entries.add(t); }
    public List<Transaction> getTransactions(String accountID) {
        return entries.stream().filter(t -> t.accountID().equals(accountID)).toList();
    }
}
