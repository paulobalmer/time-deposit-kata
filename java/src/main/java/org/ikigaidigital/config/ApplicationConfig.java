package org.ikigaidigital.config;

import org.ikigaidigital.TimeDepositCalculator;
import org.ikigaidigital.application.TimeDepositService;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.port.out.WithdrawalRepository;
import org.ikigaidigital.interest.InterestPolicies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Wires the framework-free domain and application layers into Spring.
 */
@Configuration(proxyBeanMethods = false)
class ApplicationConfig {

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    TimeDepositCalculator timeDepositCalculator() {
        return new TimeDepositCalculator(InterestPolicies.defaults());
    }

    @Bean
    TimeDepositService timeDepositService(TimeDepositRepository timeDeposits,
                                          WithdrawalRepository withdrawals,
                                          TimeDepositCalculator calculator) {
        return new TimeDepositService(timeDeposits, withdrawals, calculator);
    }
}
