package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.Claim;
import com.rulesninja.rules.demos.model.ClaimStatus;
import com.rulesninja.rules.demos.model.ClaimType;
import com.rulesninja.rules.demos.model.Policy;
import com.rulesninja.rules.engine.adaptors.model.RuleResults;

class ClaimsManagementWrapperTest {

    private final ClaimsManagementRules rules = new ClaimsManagementRules();

    private static Claim claim(double amount) {
        Policy policy = new Policy();
        policy.setPolicyAgeDays(400);
        policy.setCoverageLimit(100_000);
        Claim claim = new Claim();
        claim.setClaimId("C-" + amount);
        claim.setClaimType(ClaimType.AUTO);
        claim.setPolicy(policy);
        claim.setAmountClaimed(amount);
        return claim;
    }

    @Test
    void theResultReturnsTheSameClaimInstanceThatWasUpdated() throws Exception {
        Claim claim = claim(1000);
        RuleResults results = rules.processClaim(claim);
        assertEquals(1, results.getFacts().size());
        assertSame(claim, results.getFacts().get(0));
        assertNotEquals(ClaimStatus.PENDING, claim.getStatus(), "a rule decided the claim");
    }

    @Test
    void everyDecisionIsExplainedByAtLeastOneReason() throws Exception {
        Claim claim = claim(1000);
        rules.processClaim(claim);
        assertFalse(claim.getReasons().isEmpty());
    }

    @Test
    void claimsProcessedBackToBackDoNotShareState() throws Exception {
        Claim small = claim(1000);
        Claim large = claim(30_000);
        rules.processClaim(small);
        rules.processClaim(large);
        assertFalse(small.isAdjusterRequired());
        assertTrue(large.isAdjusterRequired());
        assertNotSame(small.getReasons(), large.getReasons());
    }

    @Test
    void theRulesThatFiredAreListedInTheResult() throws Exception {
        RuleResults results = rules.processClaim(claim(1000));
        assertTrue(results.getFiredRuleCount() > 0);
        assertEquals(results.getFiredRuleCount(), results.getRulesFired().size());
    }
}
