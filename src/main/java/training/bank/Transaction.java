package training.bank;

import java.math.BigDecimal;
import java.time.Instant;

public record Transaction(String accountID, String operation, BigDecimal amount, Instant createdAt) {}
