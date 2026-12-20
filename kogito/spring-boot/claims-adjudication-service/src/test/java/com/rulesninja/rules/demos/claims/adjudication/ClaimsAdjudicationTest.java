package com.rulesninja.rules.demos.claims.adjudication;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

/** Calls the REST endpoints that Kogito generates from ClaimsAdjudication.bpmn, ClaimCoverage.dmn and the rule units. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClaimsAdjudicationTest {

    @Autowired
    TestRestTemplate rest;

    private static Map<String, Object> claim(String type, String tier, boolean active, int ageDays, double limit,
                                             double deductible, double amount, int delay, int prior) {
        return Map.of("claimId", "C-1", "claimType", type, "amountClaimed", amount, "reportingDelayDays", delay, "priorClaims", prior,
            "policy", Map.of("policyNumber", "P-1", "tier", tier, "active", active, "policyAgeDays", ageDays,
                "coverageLimit", limit, "deductible", deductible));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> adjudicate(Map<String, Object> claim) {
        ResponseEntity<Map> response = rest.postForEntity("/claims_adjudication", Map.of("claim", claim), Map.class);
        assertThat(response.getStatusCode().value()).isEqualTo(201);
        return (Map<String, Object>) response.getBody().get("claim");
    }

    @Test
    void approvesAStandardAutoClaimAtEightyPercentLessTheDeductible() {
        Map<String, Object> claim = adjudicate(claim("AUTO", "STANDARD", true, 400, 50000, 500, 5000, 3, 0));
        assertThat(claim.get("status")).isEqualTo("APPROVED");
        assertThat(((Number) claim.get("coveragePercentage")).doubleValue()).isEqualTo(80.0);
        assertThat(claim.get("fraudRisk")).isEqualTo("LOW");
        assertThat(((Number) claim.get("approvedAmount")).doubleValue()).isEqualTo(3500.0);
    }

    @Test
    @SuppressWarnings("unchecked")
    void deniesAClaimOnAnInactivePolicyWithoutSettling() {
        Map<String, Object> claim = adjudicate(claim("AUTO", "STANDARD", false, 400, 50000, 500, 5000, 3, 0));
        assertThat(claim.get("status")).isEqualTo("DENIED");
        assertThat(((Number) claim.get("approvedAmount")).doubleValue()).isEqualTo(0.0);
        assertThat((List<String>) claim.get("reasons")).contains("The policy is not active");
    }

    @Test
    void sendsHighFraudRiskClaimsToManualReview() {
        Map<String, Object> claim = adjudicate(claim("HOME", "PREMIUM", true, 900, 200000, 1000, 40000, 45, 1));
        assertThat(claim.get("fraudRisk")).isEqualTo("HIGH");
        assertThat(claim.get("status")).isEqualTo("MANUAL_REVIEW");
        assertThat(claim.get("adjusterRequired")).isEqualTo(true);
    }

    @Test
    @SuppressWarnings("unchecked")
    void exposesTheCoverageDecisionOnItsOwnEndpoint() {
        Map<String, Object> request = Map.of("Claim", claim("AUTO", "STANDARD", true, 400, 50000, 500, 5000, 3, 0));
        ResponseEntity<Map> response = rest.postForEntity("/Claim Coverage", request, Map.class);
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(((Number) response.getBody().get("Coverage Percentage")).doubleValue()).isEqualTo(80.0);
        assertThat(response.getBody().get("Fraud Risk")).isEqualTo("LOW");
    }
}
