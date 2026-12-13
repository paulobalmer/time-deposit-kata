package org.ikigaidigital.application;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.Withdrawal;

import java.util.List;

/**
 * A time deposit together with its withdrawals, as returned by the use cases.
 */
public record TimeDepositDetails(TimeDeposit deposit, List<Withdrawal> withdrawals) {

    public TimeDepositDetails {
        withdrawals = List.copyOf(withdrawals);
    }
}
