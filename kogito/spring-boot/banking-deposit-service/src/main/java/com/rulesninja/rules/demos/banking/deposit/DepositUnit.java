package com.rulesninja.rules.demos.banking.deposit;

import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;

import com.rulesninja.rules.demos.model.Deposit;

/** Rule unit: the deposits the funds availability rules work on. Kogito exposes it as a REST endpoint. */
public class DepositUnit implements RuleUnitData {

    private final DataStore<Deposit> deposits = DataSource.createStore();

    public DataStore<Deposit> getDeposits() {
        return deposits;
    }
}
