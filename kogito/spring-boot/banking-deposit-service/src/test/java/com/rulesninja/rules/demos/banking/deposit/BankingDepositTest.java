package com.rulesninja.rules.demos.banking.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

/** Calls the REST endpoint that Kogito generates from the DepositUnit rule unit and its ProcessedDeposits query. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BankingDepositTest {

    @Autowired
    TestRestTemplate rest;

    private static Map<String, Object> deposit(String id, String type, double amount) {
        return Map.of("id", id, "type", type, "amount", amount, "maxAvailabilityAmount", 500,
            "customer", Map.of("accountNumber", "ABC123", "lastName", "White", "firstName", "Walter", "age", 61));
    }

    private List<Map<String, Object>> process(Map<String, Object>... deposits) {
        ResponseEntity<List<Map<String, Object>>> response = rest.exchange("/processed-deposits", HttpMethod.POST,
            new HttpEntity<>(Map.of("deposits", List.of(deposits))), new ParameterizedTypeReference<>() { });
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        return response.getBody();
    }

    private static Map<String, Object> byId(List<Map<String, Object>> results, String id) {
        return results.stream().filter(d -> id.equals(d.get("id"))).findFirst().orElseThrow();
    }

    @Test
    @SuppressWarnings("unchecked")
    void holdsAWholePersonalCheckForFiveDaysWhenItIsLarge() {
        Map<String, Object> result = byId(process(deposit("d1", "PersonalCheck", 650)), "d1");
        assertThat(((Number) result.get("amountAvailable")).doubleValue()).isEqualTo(0.0);
        assertThat(((Number) result.get("amountOnHold")).doubleValue()).isEqualTo(650.0);
        assertThat(((Number) result.get("numberOfDaysOnHold")).intValue()).isEqualTo(5);
    }

    @Test
    @SuppressWarnings("unchecked")
    void makesPayrollChecksAvailableImmediately() {
        Map<String, Object> result = byId(process(deposit("d2", "PayrollCheck", 1750)), "d2");
        assertThat(((Number) result.get("amountAvailable")).doubleValue()).isEqualTo(1750.0);
        assertThat(((Number) result.get("amountOnHold")).doubleValue()).isEqualTo(0.0);
        assertThat(((Number) result.get("numberOfDaysOnHold")).intValue()).isEqualTo(0);
    }

    @Test
    @SuppressWarnings("unchecked")
    void splitsAWireTransferAtTheMaximumAvailabilityAmount() {
        Map<String, Object> result = byId(process(deposit("d3", "WireTransfer", 800)), "d3");
        assertThat(((Number) result.get("amountAvailable")).doubleValue()).isEqualTo(500.0);
        assertThat(((Number) result.get("amountOnHold")).doubleValue()).isEqualTo(300.0);
        assertThat(((Number) result.get("numberOfDaysOnHold")).intValue()).isEqualTo(1);
    }

    @Test
    @SuppressWarnings("unchecked")
    void processesSeveralDepositsInOneCall() {
        List<Map<String, Object>> results = process(deposit("a", "PersonalCheck", 100), deposit("b", "Cash", 100));
        assertThat(results).hasSize(2);
        assertThat(((Number) byId(results, "a").get("numberOfDaysOnHold")).intValue()).isEqualTo(3);
        assertThat(((Number) byId(results, "b").get("amountAvailable")).doubleValue()).isEqualTo(100.0);
    }
}
