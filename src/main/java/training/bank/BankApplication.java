package training.bank;

import java.util.Arrays;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BankApplication {
    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--xml")) {
            training.xml.XmlBank.run();
            return;
        }
        SpringApplication.run(BankApplication.class, args);
    }
}
