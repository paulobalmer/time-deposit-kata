package org.ikigaidigital.application.port.in;

import org.ikigaidigital.application.TimeDepositDetails;

import java.time.LocalDate;
import java.util.List;

public interface UpdateAllBalancesUseCase {

    /**
     * Adds one month of interest to every time deposit as of the given date and stores the result.
     *
     * @return all time deposits after the update, ordered by id
     */
    List<TimeDepositDetails> updateAll(LocalDate asOfDate);
}
