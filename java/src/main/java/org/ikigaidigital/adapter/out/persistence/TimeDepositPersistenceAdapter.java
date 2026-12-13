package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.Amounts;
import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.Withdrawal;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.port.out.WithdrawalRepository;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;

@Component
class TimeDepositPersistenceAdapter implements TimeDepositRepository, WithdrawalRepository {

    private final TimeDepositJpaRepository timeDeposits;
    private final WithdrawalJpaRepository withdrawals;

    TimeDepositPersistenceAdapter(TimeDepositJpaRepository timeDeposits, WithdrawalJpaRepository withdrawals) {
        this.timeDeposits = timeDeposits;
        this.withdrawals = withdrawals;
    }

    @Override
    public List<TimeDeposit> findAll() {
        return timeDeposits.findAllByOrderByIdAsc().stream().map(TimeDepositPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<TimeDeposit> findAllForUpdate() {
        return timeDeposits.findAllForUpdateOrderById().stream().map(TimeDepositPersistenceAdapter::toDomain).toList();
    }

    @Override
    public void saveAll(List<TimeDeposit> deposits) {
        for (TimeDeposit deposit : deposits) {
            // Already managed when loaded in the same transaction: no extra query.
            TimeDepositEntity entity = timeDeposits.getReferenceById(deposit.getId());
            entity.setBalance(Amounts.toDecimal(deposit.getBalance()));
            entity.setLastInterestAppliedDate(deposit.getLastInterestAppliedDate());
        }
    }

    @Override
    public Map<Integer, List<Withdrawal>> findAllByTimeDepositId() {
        return withdrawals.findAllByOrderByTimeDepositIdAscDateAscIdAsc().stream()
                .collect(groupingBy(WithdrawalEntity::getTimeDepositId, LinkedHashMap::new,
                        mapping(TimeDepositPersistenceAdapter::toDomain, toList())));
    }

    private static TimeDeposit toDomain(TimeDepositEntity entity) {
        return new TimeDeposit(entity.getId(), entity.getPlanType(), Amounts.toDouble(entity.getBalance()),
                entity.getOpenedDate(), entity.getLastInterestAppliedDate());
    }

    private static Withdrawal toDomain(WithdrawalEntity entity) {
        return new Withdrawal(entity.getId(), entity.getAmount(), entity.getDate());
    }
}
