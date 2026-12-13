package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.Amounts;
import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.Withdrawal;
import org.ikigaidigital.adapter.in.web.api.TimeDepositsApi;
import org.ikigaidigital.adapter.in.web.api.model.TimeDepositDto;
import org.ikigaidigital.adapter.in.web.api.model.WithdrawalDto;
import org.ikigaidigital.application.TimeDepositDetails;
import org.ikigaidigital.application.port.in.GetAllTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateAllBalancesUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Implements the interface generated from {@code openapi.yaml}; mapping and routing only.
 */
@RestController
class TimeDepositController implements TimeDepositsApi {

    private final GetAllTimeDepositsUseCase getAllTimeDeposits;
    private final UpdateAllBalancesUseCase updateAllBalances;
    private final Clock clock;

    TimeDepositController(GetAllTimeDepositsUseCase getAllTimeDeposits,
                          UpdateAllBalancesUseCase updateAllBalances,
                          Clock clock) {
        this.getAllTimeDeposits = getAllTimeDeposits;
        this.updateAllBalances = updateAllBalances;
        this.clock = clock;
    }

    @Override
    public ResponseEntity<List<TimeDepositDto>> getAllTimeDeposits() {
        return ResponseEntity.ok(toDtos(getAllTimeDeposits.getAll()));
    }

    @Override
    public ResponseEntity<List<TimeDepositDto>> updateAllBalances(LocalDate date) {
        LocalDate asOfDate = date != null ? date : LocalDate.now(clock);
        return ResponseEntity.ok(toDtos(updateAllBalances.updateAll(asOfDate)));
    }

    private static List<TimeDepositDto> toDtos(List<TimeDepositDetails> details) {
        return details.stream().map(TimeDepositController::toDto).toList();
    }

    private static TimeDepositDto toDto(TimeDepositDetails details) {
        TimeDeposit deposit = details.deposit();
        return new TimeDepositDto(
                deposit.getId(),
                deposit.getPlanType(),
                Amounts.toDecimal(deposit.getBalance()),
                deposit.getOpenedDate(),
                details.withdrawals().stream().map(TimeDepositController::toDto).toList())
                .lastInterestAppliedDate(deposit.getLastInterestAppliedDate());
    }

    private static WithdrawalDto toDto(Withdrawal withdrawal) {
        return new WithdrawalDto(withdrawal.id(), withdrawal.amount(), withdrawal.date());
    }
}
