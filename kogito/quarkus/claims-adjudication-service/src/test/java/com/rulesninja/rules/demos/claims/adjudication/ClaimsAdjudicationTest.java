package com.rulesninja.rules.demos.claims.adjudication;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class ClaimsAdjudicationTest {

    private static String claim(String type, String tier, boolean active, int ageDays, double limit, double deductible,
                                double amount, int delay, int prior) {
        return """
            { "claim": { "claimId": "C-1", "claimType": "%s", "amountClaimed": %s, "reportingDelayDays": %d, "priorClaims": %d,
              "policy": { "policyNumber": "P-1", "tier": "%s", "active": %s, "policyAgeDays": %d, "coverageLimit": %s, "deductible": %s } } }
            """.formatted(type, amount, delay, prior, tier, active, ageDays, limit, deductible);
    }

    private io.restassured.response.ValidatableResponse adjudicate(String body) {
        return given().contentType(ContentType.JSON).body(body).when().post("/claims_adjudication").then().statusCode(201);
    }

    @Test
    void approvesAStandardAutoClaimAtEightyPercentLessDeductible() {
        adjudicate(claim("AUTO", "STANDARD", true, 400, 50000, 500, 5000, 3, 0))
            .body("claim.status", is("APPROVED"))
            .body("claim.coveragePercentage", is(80.0f))
            .body("claim.fraudRisk", is("LOW"))
            .body("claim.approvedAmount", is(3500.0f));
    }

    @Test
    void deniesAClaimOnAnInactivePolicyWithoutSettling() {
        adjudicate(claim("AUTO", "STANDARD", false, 400, 50000, 500, 5000, 3, 0))
            .body("claim.status", is("DENIED"))
            .body("claim.approvedAmount", is(0.0f))
            .body("claim.reasons", hasItem("The policy is not active"));
    }

    @Test
    void sendsHighFraudRiskClaimsToManualReview() {
        adjudicate(claim("HOME", "PREMIUM", true, 900, 200000, 1000, 40000, 45, 1))
            .body("claim.fraudRisk", is("HIGH"))
            .body("claim.status", is("MANUAL_REVIEW"))
            .body("claim.adjusterRequired", is(true));
    }
}
