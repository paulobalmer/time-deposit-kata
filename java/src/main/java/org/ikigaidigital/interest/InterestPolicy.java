package org.ikigaidigital.interest;

/**
 * Interest rule of one plan type. New plans, or more complex rules, are added by implementing
 * this interface and registering the implementation in {@link InterestPolicies}.
 */
public interface InterestPolicy {

    /**
     * @param balance   current balance of the deposit
     * @param ageInDays whole days between the opening date and the as-of date
     * @return the unrounded interest for one month; {@code 0} when the deposit earns nothing
     */
    double monthlyInterest(double balance, long ageInDays);

    /** Policy for plan types that never earn interest. */
    InterestPolicy NONE = (balance, ageInDays) -> 0;
}
