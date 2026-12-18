package training.xml;

import org.springframework.context.support.ClassPathXmlApplicationContext;
import training.bank.AccountBasicCLI;
import training.bank.MyCLI;

public final class XmlBank {
    private XmlBank() {}

    public static void run() {
        try (var ctx = new ClassPathXmlApplicationContext("props.xml")) {
            var input = ctx.getBean(MyCLI.class).getScanner();
            var cli = ctx.getBean(AccountBasicCLI.class);
            System.out.println("1 List | 2 Create | 7 Exit");
            while (input.hasNextLine()) {
                try {
                    switch (input.nextLine().strip()) {
                        case "1" -> cli.getAccounts("1");
                        case "2" -> cli.createAccountRequest("1");
                        case "7" -> { return; }
                        default -> System.out.println("Unknown command");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid account type");
                } catch (java.util.NoSuchElementException ex) {
                    return;
                }
            }
        }
    }
}
