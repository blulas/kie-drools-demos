package com.rulesninja.rules.demos.corebanking;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

/** Calls the REST endpoint that Kogito generates from CoreBanking.dmn. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CoreBankingTest {

    @Autowired
    TestRestTemplate rest;

    @SuppressWarnings("unchecked")
    private Map<String, Object> decide(String accountType, double balance, int creditScore, int yearsWithBank,
                                       String transactionType, double amount) {
        Map<String, Object> request = Map.of(
            "Account", Map.of("accountType", accountType, "balance", balance),
            "Customer", Map.of("creditScore", creditScore, "yearsWithBank", yearsWithBank, "monthlyIncome", 6000),
            "Transaction", Map.of("transactionType", transactionType, "amount", amount));
        ResponseEntity<Map> response = rest.postForEntity("/Core Banking", request, Map.class);
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        return response.getBody();
    }

    @Test
    void aLongStandingCustomerWithGoodCreditIsGoldWithNoFeeAndABigOverdraft() {
        Map<String, Object> result = decide("CHECKING", 100, 750, 10, "PAYMENT", 100);
        assertThat(result.get("Customer Tier")).isEqualTo("GOLD");
        assertThat(((Number) result.get("Monthly Fee")).doubleValue()).isEqualTo(0.0);
        assertThat(((Number) result.get("Overdraft Limit")).doubleValue()).isEqualTo(5000.0);
        assertThat(result.get("Transaction Decision")).isEqualTo("APPROVE");
    }

    @Test
    void aNewCustomerIsStandardAndPaysTheStandardCheckingFee() {
        Map<String, Object> result = decide("CHECKING", 1000, 600, 1, "PAYMENT", 100);
        assertThat(result.get("Customer Tier")).isEqualTo("STANDARD");
        assertThat(((Number) result.get("Monthly Fee")).doubleValue()).isEqualTo(12.0);
        assertThat(((Number) result.get("Available Funds")).doubleValue()).isEqualTo(1000.0);
    }

    @Test
    void aSilverCustomerWithMiddlingCreditGetsAFiveHundredOverdraft() {
        Map<String, Object> result = decide("CHECKING", 5000, 620, 3, "PAYMENT", 100);
        assertThat(result.get("Customer Tier")).isEqualTo("SILVER");
        assertThat(((Number) result.get("Overdraft Limit")).doubleValue()).isEqualTo(500.0);
    }

    @Test
    void aSilverCustomerWithCreditOfSixHundredFiftyGetsAThousandOverdraft() {
        Map<String, Object> result = decide("CHECKING", 5000, 650, 3, "PAYMENT", 100);
        assertThat(result.get("Customer Tier")).isEqualTo("SILVER");
        assertThat(((Number) result.get("Overdraft Limit")).doubleValue()).isEqualTo(1000.0);
    }

    @Test
    void declinesATransactionThatExceedsTheAvailableFunds() {
        Map<String, Object> result = decide("SAVINGS", 500, 600, 1, "PAYMENT", 800);
        assertThat(result.get("Transaction Decision")).isEqualTo("DECLINE");
    }

    @Test
    void sendsVeryLargeTransactionsToReview() {
        Map<String, Object> result = decide("CHECKING", 100000, 700, 2, "PAYMENT", 12000);
        assertThat(result.get("Customer Tier")).isEqualTo("GOLD");
        assertThat(result.get("Transaction Decision")).isEqualTo("REVIEW");
    }

    private double number(Map<String, Object> result, String decision) {
        return ((Number) result.get(decision)).doubleValue();
    }

    @Test
    void checkingFeesFallWithTheTier() {
        assertThat(number(decide("CHECKING", 60000, 600, 0, "PAYMENT", 10), "Monthly Fee")).as("gold").isEqualTo(0.0);
        assertThat(number(decide("CHECKING", 6000, 700, 4, "PAYMENT", 10), "Monthly Fee")).as("silver").isEqualTo(5.0);
        assertThat(number(decide("CHECKING", 100, 500, 1, "PAYMENT", 10), "Monthly Fee")).as("standard").isEqualTo(12.0);
    }

    @Test
    void savingsFees() {
        assertThat(number(decide("SAVINGS", 60000, 600, 0, "PAYMENT", 10), "Monthly Fee")).as("gold").isEqualTo(0.0);
        assertThat(number(decide("SAVINGS", 6000, 700, 4, "PAYMENT", 10), "Monthly Fee")).as("silver").isEqualTo(0.0);
        assertThat(number(decide("SAVINGS", 100, 500, 1, "PAYMENT", 10), "Monthly Fee")).as("standard").isEqualTo(3.0);
    }

    @Test
    void moneyMarketFees() {
        assertThat(number(decide("MONEY_MARKET", 60000, 600, 0, "PAYMENT", 10), "Monthly Fee")).as("gold").isEqualTo(0.0);
        assertThat(number(decide("MONEY_MARKET", 6000, 700, 4, "PAYMENT", 10), "Monthly Fee")).as("silver").isEqualTo(10.0);
        assertThat(number(decide("MONEY_MARKET", 100, 500, 1, "PAYMENT", 10), "Monthly Fee")).as("standard").isEqualTo(20.0);
    }

    @Test
    void onlyCheckingAccountsHaveAnOverdraft() {
        assertThat(number(decide("SAVINGS", 60000, 800, 12, "PAYMENT", 10), "Overdraft Limit")).isEqualTo(0.0);
        assertThat(number(decide("MONEY_MARKET", 60000, 800, 12, "PAYMENT", 10), "Overdraft Limit")).isEqualTo(0.0);
    }

    @Test
    void availableFundsAreTheBalancePlusTheOverdraft() {
        Map<String, Object> result = decide("CHECKING", 60000, 700, 5, "PAYMENT", 10);
        assertThat(number(result, "Available Funds")).isEqualTo(65000.0);
    }

    @Test
    void creditScoreBelowSixHundredIsNotSilver() {
        assertThat(decide("CHECKING", 6000, 599, 4, "PAYMENT", 10).get("Customer Tier")).isEqualTo("STANDARD");
        assertThat(decide("CHECKING", 6000, 600, 4, "PAYMENT", 10).get("Customer Tier")).isEqualTo("SILVER");
    }

    @Test
    void aLargeTransferFromAStandardCustomerGoesToReviewButNotFromAGoldCustomer() {
        assertThat(decide("SAVINGS", 8000, 500, 1, "TRANSFER", 5001).get("Transaction Decision")).isEqualTo("REVIEW");
        assertThat(decide("SAVINGS", 60000, 500, 1, "TRANSFER", 5001).get("Transaction Decision")).isEqualTo("APPROVE");
    }

    @Test
    void aTransactionOfTenThousandOrMoreAlwaysGoesToReview() {
        assertThat(decide("CHECKING", 60000, 700, 5, "PAYMENT", 10000).get("Transaction Decision")).isEqualTo("REVIEW");
        assertThat(decide("CHECKING", 60000, 700, 5, "PAYMENT", 9999).get("Transaction Decision")).isEqualTo("APPROVE");
    }

    @Test
    void everyDecisionIsReturned() {
        assertThat(decide("CHECKING", 100, 600, 1, "PAYMENT", 10).keySet())
            .contains("Customer Tier", "Monthly Fee", "Overdraft Limit", "Available Funds", "Transaction Decision");
    }
}
