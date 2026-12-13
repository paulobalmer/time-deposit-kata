package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end through HTTP, the application service and a real PostgreSQL (Testcontainers).
 * Expected balances are literals captured from the original calculator.
 */
@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration")
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TimeDepositApiIntegrationTest.FixedClock.class})
@Sql("/db/test-data.sql")
class TimeDepositApiIntegrationTest {

    /** "Today" for the tests: 2024-02-15. */
    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2024-02-15T10:00:00Z"), ZoneId.of("UTC"));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void shouldReturnAllTimeDepositsWithTheirWithdrawals() throws Exception {
        mockMvc.perform(get("/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                // field order of the brief, amounts with two decimals
                .andExpect(content().string(startsWith(
                        "[{\"id\":1,\"planType\":\"basic\",\"balance\":1234567.00,\"openedDate\":\"2024-01-01\","
                                + "\"lastInterestAppliedDate\":null,\"withdrawals\":[{\"id\":2,\"amount\":250.50,")))
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].planType").value("basic"))
                .andExpect(jsonPath("$[0].balance").value(1234567.00))
                .andExpect(jsonPath("$[0].openedDate").value("2024-01-01"))
                .andExpect(jsonPath("$[0].lastInterestAppliedDate").isEmpty())
                .andExpect(jsonPath("$[0].withdrawals.length()").value(2))
                .andExpect(jsonPath("$[0].withdrawals[0].id").value(2))
                .andExpect(jsonPath("$[0].withdrawals[0].amount").value(250.50))
                .andExpect(jsonPath("$[0].withdrawals[0].date").value("2024-01-20"))
                .andExpect(jsonPath("$[0].withdrawals[1].id").value(1))
                .andExpect(jsonPath("$[1].withdrawals").isEmpty())
                .andExpect(jsonPath("$[2].withdrawals[0].amount").value(99.99))
                .andExpect(jsonPath("$[3].planType").value("gold"))
                .andExpect(jsonPath("$[3].lastInterestAppliedDate").value("2023-06-01"));
    }

    @Test
    void shouldUpdateAllBalancesAsOfTheGivenDateAndPersistThem() throws Exception {
        mockMvc.perform(post("/time-deposits/balance-updates").param("date", "2024-04-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].balance").value(1235595.81))
                .andExpect(jsonPath("$[0].lastInterestAppliedDate").value("2024-04-10"))
                .andExpect(jsonPath("$[0].withdrawals.length()").value(2))
                .andExpect(jsonPath("$[1].balance").value(1237654.31))
                .andExpect(jsonPath("$[2].balance").value(10041.67))
                .andExpect(jsonPath("$[3].balance").value(500.00))
                .andExpect(jsonPath("$[3].lastInterestAppliedDate").value("2023-06-01"));

        assertThat(storedBalances()).containsExactly(
                new BigDecimal("1235595.81"),
                new BigDecimal("1237654.31"),
                new BigDecimal("10041.67"),
                new BigDecimal("500.00"));

        mockMvc.perform(get("/time-deposits"))
                .andExpect(jsonPath("$[1].balance").value(1237654.31))
                .andExpect(jsonPath("$[1].lastInterestAppliedDate").value("2024-04-10"));
    }

    @Test
    void shouldDefaultTheDateToToday() throws Exception {
        mockMvc.perform(post("/time-deposits/balance-updates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].balance").value(1235595.81))
                .andExpect(jsonPath("$[0].lastInterestAppliedDate").value("2024-02-15"))
                .andExpect(jsonPath("$[1].balance").value(1237654.31))
                .andExpect(jsonPath("$[1].lastInterestAppliedDate").value("2024-02-15"))
                // premium earns only after 45 days: 2024-01-01 -> 2024-02-15 is exactly 45
                .andExpect(jsonPath("$[2].balance").value(10000.00))
                .andExpect(jsonPath("$[2].lastInterestAppliedDate").isEmpty());
    }

    @Test
    void shouldApplyInterestAgainOnEveryCallStartingFromTheStoredBalance() throws Exception {
        mockMvc.perform(post("/time-deposits/balance-updates").param("date", "2024-02-15"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/time-deposits/balance-updates").param("date", "2024-04-10"))
                .andExpect(status().isOk());

        assertThat(storedBalances()).containsExactly(
                new BigDecimal("1236625.47"),
                new BigDecimal("1240748.45"),
                new BigDecimal("10041.67"),
                new BigDecimal("500.00"));
    }

    @Test
    void shouldRejectAnInvalidDateWithProblemDetails() throws Exception {
        mockMvc.perform(post("/time-deposits/balance-updates").param("date", "15.02.2024"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));

        assertThat(storedBalances()).containsExactly(
                new BigDecimal("1234567.00"),
                new BigDecimal("1234567.89"),
                new BigDecimal("10000.00"),
                new BigDecimal("500.00"));
    }

    @Test
    void shouldExposeExactlyTwoBusinessEndpoints(@Autowired List<RequestMappingHandlerMapping> handlerMappings) {
        List<String> endpoints = handlerMappings.stream()
                .flatMap(mapping -> mapping.getHandlerMethods().entrySet().stream())
                .filter(entry -> entry.getValue().getBeanType().getPackageName().startsWith("org.ikigaidigital"))
                .map(Map.Entry::getKey)
                .map(Object::toString)
                .toList();

        assertThat(endpoints).containsExactlyInAnyOrder(
                "{GET [/time-deposits], produces [application/json]}",
                "{POST [/time-deposits/balance-updates], produces [application/json || application/problem+json]}");
    }

    private List<BigDecimal> storedBalances() {
        return jdbc.sql("SELECT \"balance\" FROM \"timeDeposits\" ORDER BY \"id\"").query(BigDecimal.class).list();
    }
}
