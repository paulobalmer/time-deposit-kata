package org.ikigaidigital;

import org.ikigaidigital.interest.InterestPolicies;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class TimeDepositCalculator {

    private final InterestPolicies interestPolicies;

    public TimeDepositCalculator() {
        this(InterestPolicies.defaults());
    }

    public TimeDepositCalculator(InterestPolicies interestPolicies) {
        this.interestPolicies = interestPolicies;
    }

    /**
     * Adds one month of interest to each deposit, in place, as of the given date.
     */
    public void updateBalance(List<TimeDeposit> xs, LocalDate asOfDate) {
        for (TimeDeposit deposit : xs) {
            long ageInDays = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
            double interest = interestPolicies
                    .forPlanType(deposit.getPlanType())
                    .monthlyInterest(deposit.getBalance(), ageInDays);

            double roundedInterest = new BigDecimal(interest).setScale(2, RoundingMode.HALF_UP).doubleValue();
            deposit.setBalance(deposit.getBalance() + roundedInterest);
            if (interest > 0) {
                deposit.setLastInterestAppliedDate(asOfDate);
            }
        }
    }
}
