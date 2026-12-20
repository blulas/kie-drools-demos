package com.rulesninja.rules.demos.embedded;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.rulesninja.rules.demos.model.Deposit;
import com.rulesninja.rules.engine.adaptors.RuleEngineAdaptor;
import com.rulesninja.rules.engine.adaptors.model.RuleResults;

/**
 * Decides how much of a deposit is available now and how much is held, and for how long.
 * The rules live in rules/DepositRules.drl; this class only hands the deposits to the engine.
 */
public class BankingDepositRules extends RuleEngineAdaptor {

    private static final String RULESET_NAME = "banking-deposit-rules";

    public RuleResults processDeposit(double maxAvailabilityAmount, Deposit deposit) throws Exception {
        return processDeposits(maxAvailabilityAmount, List.of(deposit));
    }

    public RuleResults processDeposits(double maxAvailabilityAmount, List<Deposit> deposits) throws Exception {

        Map<String, Object> facts = new HashMap<>();
        for (Deposit deposit : deposits) {
            deposit.setId(UUID.randomUUID().toString());
            deposit.setMaxAvailabilityAmount(maxAvailabilityAmount);
            facts.put(deposit.getId(), deposit);
        }

        return execute(RULESET_NAME, facts);
    }
}
