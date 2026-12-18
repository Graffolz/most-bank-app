package training.bank;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import static org.junit.jupiter.api.Assertions.*;

class ConsoleTest {
    @Test void xmlWiringAndOwnership() {
        try (var context = new ClassPathXmlApplicationContext("props.xml")) {
            var core = context.getBean(BankCore.class);
            var listing = context.getBean("listing", AccountListingService.class);
            var initial = core.createNewAccount(AccountType.FIXED, "first");
            assertEquals("001000001", initial.getId());
            assertFalse(initial.isWithdrawAllowed());
            assertThrows(NoSuchElementException.class, () -> listing.getClientAccount("second", initial.getId()));
            assertTrue(core.createNewAccount(AccountType.CHECKING, "first").isWithdrawAllowed());
            assertEquals(2, listing.getClientAccounts("first").size());
            assertEquals(1, listing.getClientAccountsByType("first", AccountType.FIXED).size());
        }
    }

    @Test void amountsRequirePrecisionAndRange() {
        assertEquals(new BigDecimal("0.01"), Money.amount(new BigDecimal("0.01")));
        assertEquals(new BigDecimal("99999999999999999.99"), Money.amount(new BigDecimal("99999999999999999.99")));
        assertThrows(IllegalArgumentException.class, () -> Money.amount(null));
        assertThrows(IllegalArgumentException.class, () -> Money.amount(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> Money.amount(new BigDecimal("1e30")));
    }
}
