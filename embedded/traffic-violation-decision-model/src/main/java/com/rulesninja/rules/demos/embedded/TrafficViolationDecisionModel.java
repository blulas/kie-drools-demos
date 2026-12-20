package com.rulesninja.rules.demos.embedded;

import java.util.HashMap;
import java.util.Map;

import com.rulesninja.rules.demos.model.Driver;
import com.rulesninja.rules.demos.model.Violation;
import com.rulesninja.rules.engine.adaptors.DecisionModelAdaptor;
import com.rulesninja.rules.engine.adaptors.model.DecisionModelResults;

/**
 * Evaluates the Traffic Violation decision model (src/main/resources/Traffic Violation.dmn):
 * the fine and points for a violation, and whether the driver's licence should be suspended.
 */
public class TrafficViolationDecisionModel extends DecisionModelAdaptor {

    private static final String DECISION_MODEL_NAME = "traffic-violation-decision-model";

    public DecisionModelResults processTrafficViolation(Violation violation, Driver driver) throws Exception {

        // The keys are the DMN input data names
        Map<String, Object> facts = new HashMap<>();
        facts.put("Violation", violation);
        facts.put("Driver", driver);

        return execute(DECISION_MODEL_NAME, facts);
    }
}
