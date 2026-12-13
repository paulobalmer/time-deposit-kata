package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "timeDeposits")
class TimeDepositEntity {

    @Id
    private Integer id;

    @Column(nullable = false)
    private String planType;

    @Column(nullable = false)
    private LocalDate openedDate;

    private LocalDate lastInterestAppliedDate;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    protected TimeDepositEntity() {
    }

    Integer getId() {
        return id;
    }

    String getPlanType() {
        return planType;
    }

    LocalDate getOpenedDate() {
        return openedDate;
    }

    LocalDate getLastInterestAppliedDate() {
        return lastInterestAppliedDate;
    }

    BigDecimal getBalance() {
        return balance;
    }

    void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    void setLastInterestAppliedDate(LocalDate lastInterestAppliedDate) {
        this.lastInterestAppliedDate = lastInterestAppliedDate;
    }
}
