package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.Claim;
import com.rulesninja.rules.demos.model.ClaimType;
import com.rulesninja.rules.demos.model.Policy;

/** The DMN input type tClaim takes strings and numbers only, so the Java claim is flattened before the decision runs. */
class ClaimInputMappingTest {

    private static Claim claim() {
        Policy policy = new Policy();
        policy.setTier("PREMIUM");
        policy.setDeductible(250);
        policy.setCoverageLimit(50_000);
        Claim claim = new Claim();
        claim.setClaimType(ClaimType.HEALTH);
        claim.setPolicy(policy);
        claim.setAmountClaimed(1234.5);
        claim.setReportingDelayDays(12);
        claim.setPriorClaims(2);
        return claim;
    }

    @Test
    void passesExactlyTheFieldsTheDecisionModelDeclares() {
        Map<String, Object> input = ClaimsAdjudication.claimInput(claim());
        assertEquals(Set.of("claimType", "policy", "amountClaimed", "reportingDelayDays", "priorClaims"), input.keySet());
        assertEquals(Set.of("tier"), ((Map<?, ?>) input.get("policy")).keySet());
    }

    @Test
    void enumsTravelByNameBecauseFeelComparesStrings() {
        Map<String, Object> input = ClaimsAdjudication.claimInput(claim());
        assertEquals("HEALTH", input.get("claimType"));
        assertEquals("PREMIUM", ((Map<?, ?>) input.get("policy")).get("tier"));
    }

    @Test
    void numbersKeepTheirValues() {
        Map<String, Object> input = ClaimsAdjudication.claimInput(claim());
        assertEquals(1234.5, ((Number) input.get("amountClaimed")).doubleValue());
        assertEquals(12, ((Number) input.get("reportingDelayDays")).intValue());
        assertEquals(2, ((Number) input.get("priorClaims")).intValue());
    }

    @Test
    void ruleOutputsAreNotLeakedIntoTheDecision() {
        Claim claim = claim();
        claim.setApprovedAmount(999);
        claim.setFraudRisk("HIGH");
        Map<String, Object> input = ClaimsAdjudication.claimInput(claim);
        assertFalse(input.containsKey("approvedAmount") || input.containsKey("fraudRisk") || input.containsKey("status"));
    }

    @Test
    void aClaimWithoutAPolicyIsRejectedWithAClearMessage() {
        Claim claim = claim();
        claim.setPolicy(null);
        NullPointerException e = assertThrows(NullPointerException.class, () -> ClaimsAdjudication.claimInput(claim));
        assertTrue(e.getMessage().contains("claim.policy"), e.getMessage());
    }

    @Test
    void aClaimWithoutATypeIsRejectedWithAClearMessage() {
        Claim claim = claim();
        claim.setClaimType(null);
        NullPointerException e = assertThrows(NullPointerException.class, () -> ClaimsAdjudication.claimInput(claim));
        assertTrue(e.getMessage().contains("claim.claimType"), e.getMessage());
    }

    @Test
    void adjudicatingAClaimWithoutAPolicyFailsBeforeAnyRuleRuns() {
        Claim claim = claim();
        claim.setPolicy(null);
        assertThrows(NullPointerException.class, () -> new ClaimsAdjudication().adjudicate(claim));
        assertTrue(claim.getReasons().isEmpty(), "no rule may have run");
    }

    @Test
    void theDecisionOutputsLandOnTheClaim() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setActive(true);
        claim.getPolicy().setPolicyAgeDays(400);
        new ClaimsAdjudication().adjudicate(claim);
        assertNotNull(claim.getFraudRisk(), "Fraud Risk decision was copied onto the claim");
        assertTrue(claim.getCoveragePercentage() > 0, "Coverage Percentage decision was copied onto the claim");
    }
}
