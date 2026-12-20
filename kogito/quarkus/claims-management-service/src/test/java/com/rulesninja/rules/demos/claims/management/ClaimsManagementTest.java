package com.rulesninja.rules.demos.claims.management;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;

/** Calls the REST endpoint Kogito generates for the AdjudicatedClaims query of the ClaimsManagementUnit rule unit. */
@QuarkusTest
class ClaimsManagementTest {

    private static String claim(String id, String type, boolean active, int ageDays, double limit, double deductible,
                                double amount, int delay, int prior) {
        return """
            { "claimId": "%s", "claimType": "%s", "amountClaimed": %s, "reportingDelayDays": %d, "priorClaims": %d,
              "policy": { "policyNumber": "P-1", "tier": "STANDARD", "active": %s, "policyAgeDays": %d, "coverageLimit": %s, "deductible": %s } }
            """.formatted(id, type, amount, delay, prior, active, ageDays, limit, deductible);
    }

    private ValidatableResponse adjudicate(String... claims) {
        return given().contentType(ContentType.JSON)
            .body("{ \"claims\": [" + String.join(",", claims) + "] }")
            .when().post("/adjudicated-claims")
            .then().statusCode(200);
    }

    @Test
    void approvesAnAutoClaimAtEightyPercentLessDeductible() {
        adjudicate(claim("C-1", "AUTO", true, 400, 50000, 500, 5000, 3, 0))
            .body("[0].status", is("APPROVED"))
            .body("[0].coveragePercentage", is(80.0f))
            .body("[0].approvedAmount", is(3500.0f))
            .body("[0].adjusterRequired", is(false));
    }

    @Test
    void approvesAHomeClaimAtSeventyPercent() {
        adjudicate(claim("C-1", "HOME", true, 400, 200000, 1000, 10000, 3, 0))
            .body("[0].status", is("APPROVED"))
            .body("[0].coveragePercentage", is(70.0f))
            .body("[0].approvedAmount", is(6000.0f));
    }

    @Test
    void approvesAHealthClaimAtEightyFivePercent() {
        adjudicate(claim("C-1", "HEALTH", true, 400, 100000, 200, 2000, 3, 0))
            .body("[0].coveragePercentage", is(85.0f))
            .body("[0].approvedAmount", is(1500.0f));
    }

    @Test
    void capsTheApprovedAmountAtTheCoverageLimit() {
        adjudicate(claim("C-1", "AUTO", true, 400, 10000, 500, 20000, 3, 0))
            .body("[0].status", is("APPROVED"))
            .body("[0].approvedAmount", is(9500.0f));
    }

    @Test
    void deniesAClaimOnAnInactivePolicy() {
        adjudicate(claim("C-1", "AUTO", false, 400, 50000, 500, 5000, 3, 0))
            .body("[0].status", is("DENIED"))
            .body("[0].approvedAmount", is(0.0f))
            .body("[0].reasons", hasItem("The policy is not active"));
    }

    @Test
    void deniesAClaimInsideTheWaitingPeriod() {
        adjudicate(claim("C-1", "AUTO", true, 10, 50000, 500, 5000, 3, 0))
            .body("[0].status", is("DENIED"))
            .body("[0].reasons", hasItem("The policy is inside its 30 day waiting period"));
    }

    @Test
    void deniesAClaimReportedTooLate() {
        adjudicate(claim("C-1", "AUTO", true, 400, 50000, 500, 5000, 120, 0))
            .body("[0].status", is("DENIED"))
            .body("[0].reasons", hasItem("The claim was reported more than 90 days after the incident"));
    }

    @Test
    void deniesAClaimThatDoesNotExceedTheDeductible() {
        adjudicate(claim("C-1", "AUTO", true, 400, 50000, 500, 500, 3, 0))
            .body("[0].status", is("DENIED"))
            .body("[0].reasons", hasItem("The covered amount does not exceed the deductible"));
    }

    @Test
    void sendsARepeatClaimantToManualReview() {
        adjudicate(claim("C-1", "AUTO", true, 400, 50000, 500, 5000, 3, 3))
            .body("[0].status", is("MANUAL_REVIEW"))
            .body("[0].adjusterRequired", is(true));
    }

    @Test
    void requiresAnAdjusterForALargeClaimButStillApprovesIt() {
        adjudicate(claim("C-1", "AUTO", true, 400, 100000, 500, 40000, 3, 0))
            .body("[0].status", is("APPROVED"))
            .body("[0].adjusterRequired", is(true))
            .body("[0].approvedAmount", is(31500.0f));
    }
}
