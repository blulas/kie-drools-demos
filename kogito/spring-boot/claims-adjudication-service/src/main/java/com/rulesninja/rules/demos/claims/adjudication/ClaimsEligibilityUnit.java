package com.rulesninja.rules.demos.claims.adjudication;

import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;

import com.rulesninja.rules.demos.model.Claim;

/** Rule unit: the claims the eligibility rules work on. */
public class ClaimsEligibilityUnit implements RuleUnitData {

    private final DataStore<Claim> claims = DataSource.createStore();

    public DataStore<Claim> getClaims() {
        return claims;
    }
}
