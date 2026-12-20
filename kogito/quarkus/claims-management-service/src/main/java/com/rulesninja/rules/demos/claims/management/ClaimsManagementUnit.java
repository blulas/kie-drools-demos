package com.rulesninja.rules.demos.claims.management;

import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;

import com.rulesninja.rules.demos.model.Claim;

/** Rule unit: the claims the management rules work on. Kogito generates the REST endpoint from this class and the DRL. */
public class ClaimsManagementUnit implements RuleUnitData {

    private final DataStore<Claim> claims = DataSource.createStore();

    public DataStore<Claim> getClaims() {
        return claims;
    }
}
