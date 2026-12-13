package org.ikigaidigital.interest;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class InterestPoliciesTest {

    @Test
    void shouldReturnNoInterestForUnknownPlanTypes() {
        assertThat(InterestPolicies.defaults().forPlanType("gold").monthlyInterest(10000.0, 400)).isZero();
    }

    @Test
    void shouldLetANewPlanBeAddedWithoutChangingTheCalculator() {
        InterestPolicies policies = new InterestPolicies(Map.of(
                "flat", (balance, ageInDays) -> 1.234));
        TimeDeposit deposit = new TimeDeposit(1, "flat", 100.0, LocalDate.of(2024, 1, 1));

        new TimeDepositCalculator(policies).updateBalance(List.of(deposit), LocalDate.of(2024, 1, 2));

        assertThat(deposit.getBalance()).isEqualTo(101.23);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 1, 2));
    }
}
