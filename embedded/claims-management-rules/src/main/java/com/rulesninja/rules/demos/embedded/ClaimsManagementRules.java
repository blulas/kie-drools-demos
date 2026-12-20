package com.rulesninja.rules.demos.embedded;

import java.util.Map;

import com.rulesninja.rules.demos.model.Claim;
import com.rulesninja.rules.engine.adaptors.RuleEngineAdaptor;
import com.rulesninja.rules.engine.adaptors.model.RuleResults;

/**
 * Adjudicates an insurance claim with the rules in rules/ClaimsManagementRules.drl: denial rules, referral to manual
 * review, adjuster requirement, flat coverage by claim type and the approved amount.  The claim is updated in place.
 */
public class ClaimsManagementRules extends RuleEngineAdaptor {

    private static final String RULESET_NAME = "claims-management-rules";

    public RuleResults processClaim(Claim claim) throws Exception {
        return execute(RULESET_NAME, Map.of("claim", claim));
    }
}
