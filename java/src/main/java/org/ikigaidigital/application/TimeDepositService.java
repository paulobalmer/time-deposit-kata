package org.ikigaidigital.application;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.TimeDepositCalculator;
import org.ikigaidigital.Withdrawal;
import org.ikigaidigital.application.port.in.GetAllTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateAllBalancesUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.port.out.WithdrawalRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Transactional(readOnly = true)
public class TimeDepositService implements GetAllTimeDepositsUseCase, UpdateAllBalancesUseCase {

    private final TimeDepositRepository timeDeposits;
    private final WithdrawalRepository withdrawals;
    private final TimeDepositCalculator calculator;

    public TimeDepositService(TimeDepositRepository timeDeposits,
                              WithdrawalRepository withdrawals,
                              TimeDepositCalculator calculator) {
        this.timeDeposits = timeDeposits;
        this.withdrawals = withdrawals;
        this.calculator = calculator;
    }

    @Override
    public List<TimeDepositDetails> getAll() {
        return withWithdrawals(timeDeposits.findAll());
    }

    @Override
    @Transactional
    public List<TimeDepositDetails> updateAll(LocalDate asOfDate) {
        List<TimeDeposit> deposits = timeDeposits.findAllForUpdate();
        calculator.updateBalance(deposits, asOfDate);
        timeDeposits.saveAll(deposits);
        return withWithdrawals(deposits);
    }

    private List<TimeDepositDetails> withWithdrawals(List<TimeDeposit> deposits) {
        Map<Integer, List<Withdrawal>> byDeposit = withdrawals.findAllByTimeDepositId();
        return deposits.stream()
                .map(deposit -> new TimeDepositDetails(deposit, byDeposit.getOrDefault(deposit.getId(), List.of())))
                .toList();
    }
}
