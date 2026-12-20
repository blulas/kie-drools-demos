package com.rulesninja.rules.demos.banking.deposit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;

/** Calls the REST endpoint Kogito generates for the ProcessedDeposits query of the DepositUnit rule unit. */
@QuarkusTest
class DepositRulesTest {

    private static String deposit(String id, String type, double amount, double maxAvailability) {
        return """
            { "id": "%s", "type": "%s", "amount": %s, "maxAvailabilityAmount": %s,
              "customer": { "accountNumber": "ABC123", "lastName": "White", "firstName": "Walter", "age": 61 } }
            """.formatted(id, type, amount, maxAvailability);
    }

    private ValidatableResponse process(String... deposits) {
        return given().contentType(ContentType.JSON)
            .body("{ \"deposits\": [" + String.join(",", deposits) + "] }")
            .when().post("/processed-deposits")
            .then().statusCode(200);
    }

    @Test
    void cashIsAvailableImmediately() {
        process(deposit("d1", "Cash", 650, 500))
            .body("[0].amountAvailable", is(650.0f))
            .body("[0].amountOnHold", is(0.0f))
            .body("[0].numberOfDaysOnHold", is(0));
    }

    @Test
    void smallPersonalCheckIsHeldForThreeDays() {
        process(deposit("d1", "PersonalCheck", 400, 500))
            .body("[0].amountAvailable", is(0.0f))
            .body("[0].amountOnHold", is(400.0f))
            .body("[0].numberOfDaysOnHold", is(3));
    }

    @Test
    void largePersonalCheckIsHeldForFiveDays() {
        process(deposit("d1", "PersonalCheck", 650, 500))
            .body("[0].amountAvailable", is(0.0f))
            .body("[0].amountOnHold", is(650.0f))
            .body("[0].numberOfDaysOnHold", is(5));
    }

    @Test
    void payrollCheckIsAvailableImmediately() {
        process(deposit("d1", "PayrollCheck", 1750, 500))
            .body("[0].amountAvailable", is(1750.0f))
            .body("[0].amountOnHold", is(0.0f))
            .body("[0].numberOfDaysOnHold", is(0));
    }

    @Test
    void wireTransferOverTheLimitIsPartlyHeldForOneDay() {
        process(deposit("d1", "WireTransfer", 650, 500))
            .body("[0].amountAvailable", is(500.0f))
            .body("[0].amountOnHold", is(150.0f))
            .body("[0].numberOfDaysOnHold", is(1));
    }

    @Test
    void directDepositBelowTheLimitIsFullyAvailable() {
        process(deposit("d1", "DirectDeposit", 300, 500))
            .body("[0].amountAvailable", is(300.0f))
            .body("[0].amountOnHold", is(0.0f))
            .body("[0].numberOfDaysOnHold", is(0));
    }

    @Test
    void officialCheckOverTheLimitIsPartlyHeldWithoutDelay() {
        process(deposit("d1", "OfficialCheck", 900, 500))
            .body("[0].amountAvailable", is(500.0f))
            .body("[0].amountOnHold", is(400.0f))
            .body("[0].numberOfDaysOnHold", is(0));
    }

    @Test
    void severalDepositsAreProcessedInOneCall() {
        process(deposit("d1", "PersonalCheck", 650, 500), deposit("d2", "PayrollCheck", 1750, 500), deposit("d3", "Cash", 20, 500))
            .body("size()", is(3))
            .body("find { it.id == 'd1' }.numberOfDaysOnHold", is(5))
            .body("find { it.id == 'd2' }.amountAvailable", is(1750.0f))
            .body("find { it.id == 'd3' }.amountAvailable", is(20.0f));
    }
}
