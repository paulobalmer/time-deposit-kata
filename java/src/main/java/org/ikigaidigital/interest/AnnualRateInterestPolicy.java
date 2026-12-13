package org.ikigaidigital.interest;

import java.util.function.LongPredicate;

/**
 * One month of a fixed annual rate ({@code balance * annualRate / 12}), paid only while the
 * deposit's age is inside the plan's window.
 *
 * <p>The expression keeps the original evaluation order and {@code double} arithmetic, so the
 * results are bit-for-bit identical to the original calculator.
 */
public final class AnnualRateInterestPolicy implements InterestPolicy {

    /** No plan earns anything while the deposit is 30 days old or younger. */
    private static final long MINIMUM_AGE_EXCLUSIVE = 30;

    private final double annualRate;
    private final LongPredicate earnsAtAge;

    public AnnualRateInterestPolicy(double annualRate, LongPredicate earnsAtAge) {
        this.annualRate = annualRate;
        this.earnsAtAge = earnsAtAge;
    }

    @Override
    public double monthlyInterest(double balance, long ageInDays) {
        if (ageInDays > MINIMUM_AGE_EXCLUSIVE && earnsAtAge.test(ageInDays)) {
            return balance * annualRate / 12;
        }
        return 0;
    }
}
