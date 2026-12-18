package training.bank;

import java.math.BigDecimal;

final class Money {
    private Money() {}

    static BigDecimal amount(BigDecimal value) {
        if (value == null || value.signum() <= 0 || value.scale() > 2 || value.scale() < -16
                || value.precision() - value.scale() > 17) {
            throw new IllegalArgumentException("Enter a positive amount with at most two decimal places");
        }
        return value.setScale(2);
    }
}
