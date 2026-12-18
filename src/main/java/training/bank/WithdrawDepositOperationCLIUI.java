package training.bank;

import java.math.BigDecimal;

public interface WithdrawDepositOperationCLIUI {
    String requestClientAccountNumber();
    BigDecimal requestClientAmount();
}
