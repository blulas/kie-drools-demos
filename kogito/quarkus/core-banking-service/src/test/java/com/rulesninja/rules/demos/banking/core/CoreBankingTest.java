package com.rulesninja.rules.demos.banking.core;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;

/** Calls the REST endpoint Kogito generates from the "Core Banking" DMN model: POST /Core Banking. */
@QuarkusTest
class CoreBankingTest {

    private static JsonPath decide(String accountType, double balance, int creditScore, int years, String txType, double amount) {
        String body = """
            { "Account": { "accountType": "%s", "balance": %s },
              "Customer": { "creditScore": %d, "yearsWithBank": %d, "monthlyIncome": 4000 },
              "Transaction": { "transactionType": "%s", "amount": %s } }
            """.formatted(accountType, balance, creditScore, years, txType, amount);
        return given().contentType(ContentType.JSON).body(body)
            .when().post("/Core Banking")
            .then().statusCode(200)
            .extract().jsonPath();
    }

    private static JsonPath account(String accountType, double balance, int creditScore, int years) {
        return decide(accountType, balance, creditScore, years, "WITHDRAWAL", 10);
    }

    @Test
    void aHighBalanceMakesACustomerGold() {
        JsonPath r = account("CHECKING", 60000, 600, 1);
        assertEquals("GOLD", r.getString("'Customer Tier'"));
        assertEquals(0, r.getInt("'Monthly Fee'"));
        assertEquals(2000, r.getInt("'Overdraft Limit'"));
    }

    @Test
    void aLongRelationshipAndGoodCreditMakesACustomerGoldWithTheLargestOverdraft() {
        JsonPath r = account("CHECKING", 1000, 760, 12);
        assertEquals("GOLD", r.getString("'Customer Tier'"));
        assertEquals(5000, r.getInt("'Overdraft Limit'"));
        assertEquals(6000, r.getInt("'Available Funds'"));
    }

    @Test
    void aSilverCustomerPaysAFiveDollarCheckingFeeAndGetsAThousandDollarOverdraft() {
        JsonPath r = account("CHECKING", 5000, 650, 3);
        assertEquals("SILVER", r.getString("'Customer Tier'"));
        assertEquals(5, r.getInt("'Monthly Fee'"));
        assertEquals(1000, r.getInt("'Overdraft Limit'"));
    }

    @Test
    void aSilverCustomerWithCreditBetween600And649GetsAFiveHundredDollarOverdraft() {
        JsonPath r = account("CHECKING", 5000, 620, 3);
        assertEquals("SILVER", r.getString("'Customer Tier'"));
        assertEquals(500, r.getInt("'Overdraft Limit'"));
        assertEquals(5500, r.getInt("'Available Funds'"));
    }

    @Test
    void aStandardCustomerPaysTheFullCheckingFeeAndHasNoOverdraft() {
        JsonPath r = account("CHECKING", 100, 500, 1);
        assertEquals("STANDARD", r.getString("'Customer Tier'"));
        assertEquals(12, r.getInt("'Monthly Fee'"));
        assertEquals(0, r.getInt("'Overdraft Limit'"));
        assertEquals(100, r.getInt("'Available Funds'"));
    }

    @Test
    void savingsAndMoneyMarketAccountsNeverHaveAnOverdraft() {
        JsonPath savings = account("SAVINGS", 60000, 800, 12);
        assertEquals("GOLD", savings.getString("'Customer Tier'"));
        assertEquals(0, savings.getInt("'Monthly Fee'"));
        assertEquals(0, savings.getInt("'Overdraft Limit'"));
        assertEquals(3, account("SAVINGS", 100, 500, 1).getInt("'Monthly Fee'"));
        assertEquals(20, account("MONEY_MARKET", 100, 500, 1).getInt("'Monthly Fee'"));
    }

    @Test
    void aTransactionBeyondTheAvailableFundsIsDeclined() {
        assertEquals("DECLINE", decide("CHECKING", 100, 500, 1, "WITHDRAWAL", 500).getString("'Transaction Decision'"));
    }

    @Test
    void aLargeTransactionIsSentForReview() {
        assertEquals("REVIEW", decide("CHECKING", 60000, 800, 12, "WITHDRAWAL", 12000).getString("'Transaction Decision'"));
    }

    @Test
    void aLargeTransferFromAStandardCustomerIsSentForReview() {
        assertEquals("REVIEW", decide("CHECKING", 20000, 500, 1, "TRANSFER", 6000).getString("'Transaction Decision'"));
        assertEquals("APPROVE", decide("CHECKING", 20000, 500, 1, "WITHDRAWAL", 6000).getString("'Transaction Decision'"));
    }

    @Test
    void anOrdinaryTransactionIsApproved() {
        assertEquals("APPROVE", decide("CHECKING", 60000, 800, 12, "PAYMENT", 100).getString("'Transaction Decision'"));
    }
}
