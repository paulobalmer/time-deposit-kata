package org.ikigaidigital.application.port.in;

import org.ikigaidigital.application.TimeDepositDetails;

import java.util.List;

public interface GetAllTimeDepositsUseCase {

    /** All time deposits with their withdrawals, ordered by id. */
    List<TimeDepositDetails> getAll();
}
