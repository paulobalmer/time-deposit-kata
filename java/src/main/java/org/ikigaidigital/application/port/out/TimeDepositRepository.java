package org.ikigaidigital.application.port.out;

import org.ikigaidigital.TimeDeposit;

import java.util.List;

public interface TimeDepositRepository {

    /** All time deposits, ordered by id. */
    List<TimeDeposit> findAll();

    /**
     * All time deposits, ordered by id, locked until the current transaction ends so that two
     * concurrent updates cannot both apply interest to the same starting balance.
     */
    List<TimeDeposit> findAllForUpdate();

    /** Stores the balance and last-interest date of deposits that already exist. */
    void saveAll(List<TimeDeposit> deposits);
}
