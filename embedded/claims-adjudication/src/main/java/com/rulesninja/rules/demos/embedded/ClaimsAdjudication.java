package com.rulesninja.rules.demos.embedded;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.rulesninja.rules.demos.model.Claim;
import com.rulesninja.rules.engine.adaptors.DecisionModelAdaptor;
import com.rulesninja.rules.engine.adaptors.RuleEngineAdaptor;
import com.rulesninja.rules.engine.adaptors.model.DecisionModelResults;
import com.rulesninja.rules.engine.adaptors.model.RuleResults;

/**
 * Adjudicates an insurance claim in two steps.
 *
 * 1. DMN (ClaimCoverage.dmn) decides the coverage percentage (claim type by policy tier) and the fraud risk, and this
 *    class copies both onto the claim.  The DMN runs first, in Java, because the adaptors start a ruleflow without
 *    process variables, so a BPMN business rule task has no way to hand the claim to a DMN decision.
 * 2. The BPMN ruleflow (processes/ClaimsAdjudication.bpmn) runs the DRL rules: the "eligibility" group, an exclusive
 *    gateway that ends the process when the claim is DENIED, and otherwise the "settlement" group.
 *
 * The claim is updated in place; the returned results list the rules that fired, in order.
 */
public class ClaimsAdjudication extends RuleEngineAdaptor {

    private static final String RULESET_NAME = "claims-adjudication";
    private static final String DECISION_MODEL_NAME = "claims-coverage";

    private final DecisionModelAdaptor decisions = new DecisionModelAdaptor();

    public RuleResults adjudicate(Claim claim) throws Exception {

        applyCoverageDecisions(claim);

        // The ruleflow drives the rules: do not fire them separately
        return execute(RULESET_NAME, Map.of("claim", claim));
    }

    private void applyCoverageDecisions(Claim claim) throws Exception {

        DecisionModelResults results = decisions.execute(DECISION_MODEL_NAME, Map.of("Claim", claimInput(claim)));
        if (results.hasErrors()) {
            throw new IllegalStateException("Claim Coverage decision failed: " + results.getMessages());
        }

        for (var decision : results.getResults()) {
            switch (decision.getDecision()) {
                // No coverage row for the claim type and tier: leave 0, and the eligibility rules deny the claim
                case "Coverage Percentage" -> claim.setCoveragePercentage(decision.getResult() == null ? 0 : ((BigDecimal) decision.getResult()).doubleValue());
                case "Fraud Risk" -> claim.setFraudRisk((String) decision.getResult());
                default -> { }
            }
        }
    }

    /** The DMN input type tClaim: strings and numbers only, so enums are passed by name. */
    static Map<String, Object> claimInput(Claim claim) {
        Objects.requireNonNull(claim.getClaimType(), "claim.claimType is required: it selects the coverage row");
        Objects.requireNonNull(claim.getPolicy(), "claim.policy is required: its tier selects the coverage row");
        Map<String, Object> policy = new HashMap<>();
        policy.put("tier", claim.getPolicy().getTier());

        Map<String, Object> input = new HashMap<>();
        input.put("claimType", claim.getClaimType().name());
        input.put("policy", policy);
        input.put("amountClaimed", claim.getAmountClaimed());
        input.put("reportingDelayDays", claim.getReportingDelayDays());
        input.put("priorClaims", claim.getPriorClaims());
        return input;
    }
}
