package org.ikigaidigital;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Converts between the calculator's {@code double} balances and the 2-decimal amounts that are
 * stored and returned by the API.
 */
public final class Amounts {

    public static final int SCALE = 2;

    private Amounts() {
    }

    /**
     * Balances are whole cents plus floating-point noise (for example {@code 1237654.3099999998});
     * rounding to cents recovers the exact amount.
     */
    public static BigDecimal toDecimal(double amount) {
        return BigDecimal.valueOf(amount).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static double toDouble(BigDecimal amount) {
        return amount.doubleValue();
    }
}
