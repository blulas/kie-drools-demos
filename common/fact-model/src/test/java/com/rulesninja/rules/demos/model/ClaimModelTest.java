package com.rulesninja.rules.demos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ClaimModelTest {

    @Test
    void aNewClaimIsPendingWithNothingApproved() {
        Claim claim = new Claim();
        assertEquals(ClaimStatus.PENDING, claim.getStatus());
        assertEquals(0, claim.getApprovedAmount());
        assertEquals(0, claim.getCoveragePercentage());
        assertFalse(claim.isAdjusterRequired());
        assertTrue(claim.getReasons().isEmpty());
        assertNull(claim.getFraudRisk(), "fraud risk comes from the decision model, so it starts empty");
    }

    @Test
    void reasonsKeepTheOrderTheyWereAdded() {
        Claim claim = new Claim();
        claim.addReason("first");
        claim.addReason("second");
        assertEquals(List.of("first", "second"), claim.getReasons());
    }

    @Test
    void claimsDoNotShareTheirReasonList() {
        Claim a = new Claim();
        Claim b = new Claim();
        a.addReason("only on a");
        assertNotSame(a.getReasons(), b.getReasons());
        assertTrue(b.getReasons().isEmpty());
    }

    @Test
    void aNewPolicyIsActiveStandardTier() {
        Policy policy = new Policy();
        assertTrue(policy.isActive());
        assertEquals("STANDARD", policy.getTier());
        assertEquals(0, policy.getPolicyAgeDays());
        assertEquals(0, policy.getDeductible());
    }

    @Test
    void claimTypesMatchTheDecisionTableColumns() {
        // ClaimCoverage.dmn has one row per type; adding or renaming a type must be a deliberate change in both places
        assertEquals(List.of("AUTO", "HOME", "HEALTH", "TRAVEL"), java.util.Arrays.stream(ClaimType.values()).map(Enum::name).toList());
    }

    @Test
    void claimStatusValuesAreStable() {
        assertEquals(List.of("PENDING", "APPROVED", "DENIED", "MANUAL_REVIEW"),
                java.util.Arrays.stream(ClaimStatus.values()).map(Enum::name).toList());
    }
}
