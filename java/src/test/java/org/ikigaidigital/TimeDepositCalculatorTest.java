package org.ikigaidigital;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterization tests: every expected value below was captured from the original
 * (pre-refactoring) calculator and is asserted as a literal, so any change in behaviour fails.
 */
class TimeDepositCalculatorTest {

    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    private TimeDeposit applyOnce(String planType, double balance, LocalDate asOfDate) {
        TimeDeposit deposit = new TimeDeposit(1, planType, balance, OPENED);
        calculator.updateBalance(List.of(deposit), asOfDate);
        return deposit;
    }

    @Test
    void shouldAddOneMonthOfBasicInterestForTheReadmeExample() {
        TimeDeposit deposit = applyOnce("basic", 1234567.00, LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(1235595.81);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Nested
    class AgeThresholds {

        @ParameterizedTest(name = "{0} after {1} days -> {2}")
        @CsvSource({
                "basic,     30,  10000.0",
                "basic,     31,  10008.33",
                "student,   30,  10000.0",
                "student,   31,  10025.0",
                "student,  365,  10025.0",
                "student,  366,  10000.0",
                "premium,   45,  10000.0",
                "premium,   46,  10041.67",
        })
        void shouldApplyInterestOnlyInsideThePlanAgeWindow(String planType, int ageInDays, double expectedBalance) {
            TimeDeposit deposit = applyOnce(planType, 10000.0, OPENED.plusDays(ageInDays));

            assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
        }

        @Test
        void shouldNotEarnInterestWhenAsOfDateIsBeforeOpening() {
            TimeDeposit deposit = applyOnce("basic", 10000.0, OPENED.minusDays(40));

            assertThat(deposit.getBalance()).isEqualTo(10000.0);
            assertThat(deposit.getLastInterestAppliedDate()).isNull();
        }
    }

    @Nested
    class LastInterestAppliedDate {

        @Test
        void shouldRecordAsOfDateWhenInterestIsPositive() {
            TimeDeposit deposit = applyOnce("student", 10000.0, LocalDate.of(2024, 12, 31));

            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 12, 31));
        }

        @Test
        void shouldLeaveDateUntouchedWhenNoInterestIsEarned() {
            TimeDeposit deposit = new TimeDeposit(1, "basic", 1000.0, OPENED, LocalDate.of(2023, 12, 31));

            calculator.updateBalance(List.of(deposit), OPENED.plusDays(10));

            assertThat(deposit.getBalance()).isEqualTo(1000.0);
            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2023, 12, 31));
        }

        @Test
        void shouldRecordDateEvenWhenInterestRoundsDownToZeroCents() {
            TimeDeposit deposit = applyOnce("premium", 1.0, OPENED.plusDays(46));

            assertThat(deposit.getBalance()).isEqualTo(1.0);
            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 16));
        }

        @Test
        void shouldNotRecordDateForZeroBalance() {
            TimeDeposit deposit = applyOnce("basic", 0.0, OPENED.plusDays(46));

            assertThat(deposit.getBalance()).isEqualTo(0.0);
            assertThat(deposit.getLastInterestAppliedDate()).isNull();
        }
    }

    @Nested
    class Rounding {

        @Test
        void shouldRoundInterestHalfUp() {
            TimeDeposit deposit = applyOnce("basic", 6.0, OPENED.plusDays(31));

            assertThat(deposit.getBalance()).isEqualTo(6.01);
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({
                "basic,   1235596.7",
                "student, 1237654.3099999998",
                "premium, 1239711.92",
        })
        void shouldKeepTheOriginalDoubleArithmetic(String planType, double expectedBalance) {
            TimeDeposit deposit = applyOnce(planType, 1234567.89, OPENED.plusDays(100));

            assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
        }
    }

    @Test
    void shouldNeverPayInterestForUnknownPlanTypes() {
        TimeDeposit deposit = applyOnce("gold", 10000.0, OPENED.plusDays(100));

        assertThat(deposit.getBalance()).isEqualTo(10000.0);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void shouldAddOneMonthOfInterestPerCall() {
        TimeDeposit deposit = new TimeDeposit(1, "premium", 50000.0, OPENED);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 3, 1));
        assertThat(deposit.getBalance()).isEqualTo(50208.33);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 3, 1));
        assertThat(deposit.getBalance()).isEqualTo(50417.53);
    }

    @Test
    void shouldUpdateEveryDepositInTheList() {
        TimeDeposit basic = new TimeDeposit(1, "basic", 10000.0, OPENED);
        TimeDeposit student = new TimeDeposit(2, "student", 10000.0, OPENED);
        TimeDeposit premium = new TimeDeposit(3, "premium", 10000.0, OPENED);
        TimeDeposit unknown = new TimeDeposit(4, "gold", 10000.0, OPENED);

        calculator.updateBalance(List.of(basic, student, premium, unknown), OPENED.plusDays(46));

        assertThat(List.of(basic, student, premium, unknown))
                .extracting(TimeDeposit::getBalance)
                .containsExactly(10008.33, 10025.0, 10041.67, 10000.0);
    }
}
