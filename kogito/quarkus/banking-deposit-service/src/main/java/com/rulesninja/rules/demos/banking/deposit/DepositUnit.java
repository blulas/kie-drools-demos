package com.rulesninja.rules.demos.banking.deposit;

import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;

import com.rulesninja.rules.demos.model.Deposit;

/** Rule unit: the deposits the hold rules work on. Kogito generates the REST endpoint from this class and the DRL. */
public class DepositUnit implements RuleUnitData {

    private final DataStore<Deposit> deposits = DataSource.createStore();

    public DataStore<Deposit> getDeposits() {
        return deposits;
    }
}
