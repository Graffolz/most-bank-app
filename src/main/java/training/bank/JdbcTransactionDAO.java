package training.bank;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@Profile("!memory")
public class JdbcTransactionDAO implements TransactionDAO {
    private final JdbcTemplate db;
    public JdbcTransactionDAO(JdbcTemplate db) { this.db = db; }

    public void addTransaction(Transaction t) {
        db.update("INSERT INTO transactions(account_id, operation, amount, created_at) VALUES (?,?,?,?)",
                t.accountID(), t.operation(), t.amount(), t.createdAt().atOffset(java.time.ZoneOffset.UTC));
    }

    public List<Transaction> getTransactions(String id) {
        return db.query("SELECT operation, amount, created_at FROM transactions WHERE account_id=? ORDER BY id",
                (rs, row) -> new Transaction(id, rs.getString("operation"), rs.getBigDecimal("amount"),
                        rs.getObject("created_at", OffsetDateTime.class).toInstant()), id);
    }
}
