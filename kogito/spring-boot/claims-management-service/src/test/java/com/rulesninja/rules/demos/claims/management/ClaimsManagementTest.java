package com.rulesninja.rules.demos.claims.management;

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

/** Calls the REST endpoint that Kogito generates from the ClaimsUnit rule unit and its AdjudicatedClaims query. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClaimsManagementTest {

    @Autowired
    TestRestTemplate rest;

    private static Map<String, Object> claim(String type, boolean active, int ageDays, double limit, double deductible,
                                             double amount, int delay, int prior) {
        return Map.of("claimId", "C-1", "claimType", type, "amountClaimed", amount, "reportingDelayDays", delay, "priorClaims", prior,
            "policy", Map.of("policyNumber", "P-1", "tier", "STANDARD", "active", active, "policyAgeDays", ageDays,
                "coverageLimit", limit, "deductible", deductible));
    }

    private Map<String, Object> adjudicate(Map<String, Object> claim) {
        ResponseEntity<List<Map<String, Object>>> response = rest.exchange("/adjudicated-claims", HttpMethod.POST,
            new HttpEntity<>(Map.of("claims", List.of(claim))), new ParameterizedTypeReference<>() { });
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).hasSize(1);
        return response.getBody().get(0);
    }

    @Test
    void approvesAnAutoClaimAtEightyPercentLessTheDeductible() {
        Map<String, Object> result = adjudicate(claim("AUTO", true, 400, 50000, 500, 5000, 3, 0));
        assertThat(result.get("status")).isEqualTo("APPROVED");
        assertThat(((Number) result.get("approvedAmount")).doubleValue()).isEqualTo(3500.0);
    }

    @Test
    @SuppressWarnings("unchecked")
    void deniesAClaimOnAnInactivePolicy() {
        Map<String, Object> result = adjudicate(claim("AUTO", false, 400, 50000, 500, 5000, 3, 0));
        assertThat(result.get("status")).isEqualTo("DENIED");
        assertThat((List<String>) result.get("reasons")).contains("The policy is not active");
    }

    @Test
    void sendsRepeatClaimantsToManualReview() {
        Map<String, Object> result = adjudicate(claim("HOME", true, 900, 200000, 1000, 8000, 5, 3));
        assertThat(result.get("status")).isEqualTo("MANUAL_REVIEW");
        assertThat(result.get("adjusterRequired")).isEqualTo(true);
    }

    @Test
    void requiresAnAdjusterForLargeClaims() {
        Map<String, Object> result = adjudicate(claim("HEALTH", true, 900, 200000, 1000, 40000, 5, 0));
        assertThat(result.get("status")).isEqualTo("APPROVED");
        assertThat(result.get("adjusterRequired")).isEqualTo(true);
    }
}
