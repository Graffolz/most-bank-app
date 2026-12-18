package training.bank;

import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
@Profile("!memory")
public class JdbcAccountDAO implements AccountDAO {
    private static final String SELECT = "SELECT id, client_id, kind, balance FROM accounts WHERE NOT closed";
    private static final RowMapper<Account> MAP = (rs, row) -> Account.of(
            AccountType.valueOf(rs.getString("kind")), rs.getString("id"),
            rs.getString("client_id"), rs.getBigDecimal("balance"));

    private final JdbcTemplate db;
    public JdbcAccountDAO(JdbcTemplate db) { this.db = db; }

    public long nextNumber() { return db.queryForObject("SELECT NEXT VALUE FOR account_seq", Long.class); }

    public void createNewAccount(Account a) {
        db.update("INSERT INTO accounts(id, client_id, kind, balance) VALUES (?,?,?,?)",
                a.getId(), a.getClientID(), a.getAccountType().name(), a.getBalance());
    }

    public List<Account> getClientAccounts(String clientID) {
        return db.query(SELECT + " AND client_id=? ORDER BY id", MAP, clientID);
    }

    public Account getClientAccount(String owner, String id) {
        return required(db.query(SELECT + " AND id=? AND client_id=?", MAP, id, owner));
    }

    public Account destination(String id) { return required(db.query(SELECT + " AND id=?", MAP, id)); }

    private Account required(List<Account> found) {
        if (found.isEmpty()) throw new NoSuchElementException("Account not found");
        return found.get(0);
    }

    public void updateAccount(Account before, Account after) {
        int changed = db.update("UPDATE accounts SET balance=? WHERE id=? AND client_id=? AND balance=? AND NOT closed",
                after.getBalance(), before.getId(), before.getClientID(), before.getBalance());
        if (changed != 1) throw new IllegalStateException("Account changed, repeat the operation");
    }

    public void deleteAccount(Account a) {
        int changed = db.update("UPDATE accounts SET closed=TRUE WHERE id=? AND client_id=? AND NOT closed AND balance=0",
                a.getId(), a.getClientID());
        if (changed != 1) throw new IllegalStateException("Account changed, repeat the operation");
    }
}
