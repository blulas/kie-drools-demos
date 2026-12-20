package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.Claim;
import com.rulesninja.rules.demos.model.ClaimStatus;
import com.rulesninja.rules.demos.model.ClaimType;
import com.rulesninja.rules.demos.model.Policy;
import com.rulesninja.rules.engine.adaptors.model.RuleResults;

class ClaimsAdjudicationTest {

    private final ClaimsAdjudication adjudication = new ClaimsAdjudication();

    /** A healthy STANDARD AUTO claim: active policy, a year old, 5,000 claimed, 500 deductible. */
    private static Claim claim() {
        Policy policy = new Policy();
        policy.setPolicyNumber("P-1");
        policy.setTier("STANDARD");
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

    @Test
    void approvesAStandardAutoClaimAtEightyPercentLessTheDeductible() throws Exception {
        Claim claim = claim();
        RuleResults results = adjudication.adjudicate(claim);
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
        assertEquals(80.0, claim.getCoveragePercentage(), 0.001);
        assertEquals("LOW", claim.getFraudRisk());
        assertEquals(3500.0, claim.getApprovedAmount(), 0.001);
        assertEquals(List.of("Approve Claim"), results.getRulesFired());
    }

    @Test
    void coverageComesFromTheDmnByClaimTypeAndPolicyTier() throws Exception {
        Claim home = claim();
        home.setClaimType(ClaimType.HOME);
        home.getPolicy().setTier("PREMIUM");
        home.setAmountClaimed(10000);
        adjudication.adjudicate(home);
        assertEquals(90.0, home.getCoveragePercentage(), 0.001);
        assertEquals(10000 * 0.9 - 500, home.getApprovedAmount(), 0.001);

        Claim travel = claim();
        travel.setClaimType(ClaimType.TRAVEL);
        travel.getPolicy().setTier("BASIC");
        travel.setAmountClaimed(2000);
        adjudication.adjudicate(travel);
        assertEquals(50.0, travel.getCoveragePercentage(), 0.001);
        assertEquals(500.0, travel.getApprovedAmount(), 0.001);
    }

    @Test
    void deniesAClaimOnAnInactivePolicyWithoutRunningSettlement() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setActive(false);
        RuleResults results = adjudication.adjudicate(claim);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
        assertEquals(0.0, claim.getApprovedAmount(), 0.001);
        assertTrue(claim.getReasons().contains("The policy is not active"));
        // The gateway ended the process after eligibility, so no settlement rule fired
        assertEquals(List.of("Policy Not Active"), results.getRulesFired());
    }

    @Test
    void deniesAClaimInsideTheWaitingPeriod() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setPolicyAgeDays(10);
        adjudication.adjudicate(claim);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
    }

    @Test
    void deniesAClaimReportedAfterNinetyDays() throws Exception {
        Claim claim = claim();
        claim.setReportingDelayDays(91);
        adjudication.adjudicate(claim);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
    }

    @Test
    void deniesAClaimTheTierDoesNotCover() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setTier("UNKNOWN");
        RuleResults results = adjudication.adjudicate(claim);
        assertEquals(0.0, claim.getCoveragePercentage(), 0.001);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
        assertTrue(results.getRulesFired().contains("Coverage Not Provided"));
    }

    @Test
    void sendsAHighFraudRiskClaimToManualReview() throws Exception {
        Claim claim = claim();
        claim.setClaimType(ClaimType.HOME);
        claim.getPolicy().setTier("PREMIUM");
        claim.setAmountClaimed(40000);
        claim.setReportingDelayDays(45);
        claim.setPriorClaims(1);
        RuleResults results = adjudication.adjudicate(claim);
        assertEquals("HIGH", claim.getFraudRisk());
        assertEquals(ClaimStatus.MANUAL_REVIEW, claim.getStatus());
        assertTrue(claim.isAdjusterRequired());
        assertEquals(0.0, claim.getApprovedAmount(), 0.001);
        assertEquals(List.of("High Fraud Risk Goes To Review"), results.getRulesFired());
    }

    @Test
    void aLargeClaimNeedsAnAdjusterButIsStillApproved() throws Exception {
        Claim claim = claim();
        claim.setAmountClaimed(30000);
        RuleResults results = adjudication.adjudicate(claim);
        assertEquals("LOW", claim.getFraudRisk());
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
        assertTrue(claim.isAdjusterRequired());
        assertEquals(30000 * 0.8 - 500, claim.getApprovedAmount(), 0.001);
        assertEquals(List.of("Large Claim Needs An Adjuster", "Approve Claim"), results.getRulesFired());
    }

    @Test
    void deniesAClaimWhoseCoveredAmountDoesNotExceedTheDeductible() throws Exception {
        Claim claim = claim();
        claim.setAmountClaimed(600);
        RuleResults results = adjudication.adjudicate(claim);
        assertEquals(ClaimStatus.DENIED, claim.getStatus());
        assertEquals(0.0, claim.getApprovedAmount(), 0.001);
        assertEquals(List.of("Deductible Not Exceeded"), results.getRulesFired());
    }

    @Test
    void theApprovedAmountIsCappedAtTheCoverageLimit() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setCoverageLimit(2000);
        claim.setAmountClaimed(9000);
        adjudication.adjudicate(claim);
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
        assertEquals(1500.0, claim.getApprovedAmount(), 0.001);
    }

    @Test
    void deductibleIsSubtractedFromTheCoveredAmount() throws Exception {
        Claim claim = claim();
        claim.getPolicy().setDeductible(1000);
        adjudication.adjudicate(claim);
        assertEquals(3000.0, claim.getApprovedAmount(), 0.001);
        assertFalse(claim.getReasons().isEmpty());
    }
}
