package training.bank;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;

public class MyCLI implements CLIUI {
    private final Scanner scanner;
    public MyCLI() { this(new Scanner(System.in, java.nio.charset.StandardCharsets.UTF_8)); }
    public MyCLI(Scanner scanner) { this.scanner = scanner; }
    public Scanner getScanner() { return scanner; }

    public AccountType requestAccountType() {
        System.out.println("CHECKING, SAVING, FIXED");
        return AccountType.valueOf(scanner.nextLine().strip().toUpperCase(Locale.ROOT));
    }

    public String requestClientAccountNumber() {
        System.out.println("Account number");
        return scanner.nextLine().strip();
    }

    public BigDecimal requestClientAmount() {
        System.out.println("Amount");
        return new BigDecimal(scanner.nextLine().strip());
    }
}
