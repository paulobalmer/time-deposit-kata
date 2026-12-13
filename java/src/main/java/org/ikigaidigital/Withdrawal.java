package org.ikigaidigital;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Money taken out of a time deposit. Recorded and reported; the interest calculation does not use it.
 */
public record Withdrawal(int id, BigDecimal amount, LocalDate date) {
}
