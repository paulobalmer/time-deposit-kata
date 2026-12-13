package org.ikigaidigital.application.port.out;

import org.ikigaidigital.Withdrawal;

import java.util.List;
import java.util.Map;

public interface WithdrawalRepository {

    /** All withdrawals keyed by time deposit id, each list ordered by date and id. */
    Map<Integer, List<Withdrawal>> findAllByTimeDepositId();
}
