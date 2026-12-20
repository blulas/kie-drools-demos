package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.Claim;
import com.rulesninja.rules.demos.model.ClaimStatus;
import com.rulesninja.rules.demos.model.ClaimType;
import com.rulesninja.rules.demos.model.Policy;
import com.rulesninja.rules.engine.adaptors.model.RuleResults;

class ClaimsManagementRulesTest {

    private final ClaimsManagementRules rules = new ClaimsManagementRules();

    /** A healthy AUTO claim: active policy, a year old, 5,000 claimed, 500 deductible. */
    private static Claim claim() {
        Policy policy = new Policy();
        policy.setPolicyNumber("P-1");
        policy.setActive(true);
        policy.setPolicyAgeDays(365);
        policy.setCoverageLimit(50000);
        policy.setDeductible(500);

        Claim claim = new Claim();
        claim.setClaimId("C-1");
        claim.setClaimType(ClaimType.AUTO);
        claim.setPolicy(policy);
        claim.setAmountClaimed(5000);
        return claim;
    }

    private static void assertReason(Claim claim, String fragment) {
        assertTrue(claim.getReasons().stream().anyMatch(r -> r.contains(fragment)), "reasons: " + claim.getReasons());
    }

    @Test
    void approvesAtEightyPercentLessTheDeductible() throws Exception {
        Claim claim = claim();
        RuleResults results = rules.processClaim(claim);
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
        assertEquals(80.0, claim.getCoveragePercentage(), 0.001);
        assertEquals(3500.0, claim.getApprovedAmount(), 0.001);
        assertFalse(claim.isAdjusterRequired());
        assertEquals(java.util.List.of("Flat Coverage By Claim Type", "Approve Claim"), results.getRulesFired());
    }

    @Test
    void coverageDependsOnTheClaimType() throws Exception {
        double[] expected = {80, 70, 85, 70};
        ClaimType[] types = {ClaimType.AUTO, ClaimType.HOME, ClaimType.HEALTH, ClaimType.TRAVEL};
        for (int i = 0; i < types.length; i++) {
            Claim claim = claim();
            claim.setClaimType(types[i]);
            claim.setAmountClaimed(10000);
            rules.processClaim(claim);
            assertEquals(expected[i], claim.getCoveragePercentage(), 0.001, types[i].name());
            assertEquals(10000 * expected[i] / 100 - 500, claim.getApprovedAmount(), 0.001, types[i].name());
        }
    }

    @Test
    void anInactivePolicyIsDenied() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setActive(false);
        RuleResults results = rules.processClaim(claim);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
        assertEquals(0.0, claim.getApprovedAmount(), 0.001);
        assertReason(claim, "not active");
        assertEquals(java.util.List.of("Policy Not Active"), results.getRulesFired());
    }

    @Test
    void aPolicyInsideItsWaitingPeriodIsDenied() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setPolicyAgeDays(29);
        rules.processClaim(claim);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
        assertReason(claim, "waiting period");
    }

    @Test
    void aPolicyExactlyThirtyDaysOldIsPastTheWaitingPeriod() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setPolicyAgeDays(30);
        rules.processClaim(claim);
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
    }

    @Test
    void aClaimReportedAfterNinetyDaysIsDenied() throws Exception {
        Claim claim = claim();
        claim.setReportingDelayDays(91);
        rules.processClaim(claim);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
        assertReason(claim, "more than 90 days");
    }

    @Test
    void aClaimReportedOnTheNinetiethDayIsStillAccepted() throws Exception {
        Claim claim = claim();
        claim.setReportingDelayDays(90);
        rules.processClaim(claim);
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
    }

    @Test
    void threeOrMorePriorClaimsGoToManualReviewWithAnAdjuster() throws Exception {
        Claim claim = claim();
        claim.setPriorClaims(3);
        RuleResults results = rules.processClaim(claim);
        assertEquals(ClaimStatus.MANUAL_REVIEW, claim.getStatus());
        assertTrue(claim.isAdjusterRequired());
        assertEquals(0.0, claim.getApprovedAmount(), 0.001);
        assertEquals(java.util.List.of("Repeat Claimant Goes To Review"), results.getRulesFired());
    }

    @Test
    void twoPriorClaimsAreStillApproved() throws Exception {
        Claim claim = claim();
        claim.setPriorClaims(2);
        rules.processClaim(claim);
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
    }

    @Test
    void aLargeClaimNeedsAnAdjusterButIsStillApproved() throws Exception {
        Claim claim = claim();
        claim.setAmountClaimed(30000);
        rules.processClaim(claim);
        assertTrue(claim.isAdjusterRequired());
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
        assertEquals(30000 * 0.8 - 500, claim.getApprovedAmount(), 0.001);
        assertReason(claim, "require an adjuster");
    }

    @Test
    void aClaimOfExactlyTwentyFiveThousandNeedsNoAdjuster() throws Exception {
        Claim claim = claim();
        claim.setAmountClaimed(25000);
        rules.processClaim(claim);
        assertFalse(claim.isAdjusterRequired());
    }

    @Test
    void theApprovedAmountIsCappedAtTheCoverageLimit() throws Exception {
        Claim claim = claim();
        claim.setAmountClaimed(100000);
        rules.processClaim(claim);
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
        assertEquals(50000 - 500, claim.getApprovedAmount(), 0.001);
    }

    @Test
    void aCoveredAmountThatDoesNotExceedTheDeductibleIsDenied() throws Exception {
        Claim claim = claim();
        claim.setAmountClaimed(600);
        claim.getPolicy().setDeductible(500);
        rules.processClaim(claim);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
        assertEquals(0.0, claim.getApprovedAmount(), 0.001);
        assertReason(claim, "deductible");
    }

    @Test
    void aPresetCoveragePercentageIsRespected() throws Exception {
        Claim claim = claim();
        claim.setCoveragePercentage(50);
        rules.processClaim(claim);
        assertEquals(50.0, claim.getCoveragePercentage(), 0.001);
        assertEquals(2000.0, claim.getApprovedAmount(), 0.001);
    }
}
