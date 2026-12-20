package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.Driver;
import com.rulesninja.rules.demos.model.Violation;
import com.rulesninja.rules.engine.adaptors.model.DecisionModelResults;

class TrafficViolationDecisionModelTest {

    private final TrafficViolationDecisionModel model = new TrafficViolationDecisionModel();

    private static Driver driver(int points) {
        Driver d = new Driver();
        d.setName("Jane Doe");
        d.setAge(35);
        d.setState("TX");
        d.setCity("Austin");
        d.setPoints(points);
        return d;
    }

    private static Violation violation(String type, int speedLimit, int actualSpeed) {
        Violation v = new Violation();
        v.setCode("V-1");
        v.setDate(new Date());
        v.setType(type);
        v.setSpeedLimit(speedLimit);
        v.setActualSpeed(actualSpeed);
        return v;
    }

    private static Object decision(DecisionModelResults results, String name) {
        return results.getResults().stream()
            .filter(r -> r.getDecision().equals(name))
            .findFirst().orElseThrow().getResult();
    }

    @SuppressWarnings("unchecked")
    private static void assertFine(DecisionModelResults results, int amount, int points) {
        Map<String, Object> fine = (Map<String, Object>) decision(results, "Fine");
        assertEquals(0, new BigDecimal(amount).compareTo((BigDecimal) fine.get("amount")), "fine amount: " + fine);
        assertEquals(0, new BigDecimal(points).compareTo((BigDecimal) fine.get("points")), "fine points: " + fine);
    }

    private DecisionModelResults run(Violation v, Driver d) throws Exception {
        DecisionModelResults results = model.processTrafficViolation(v, d);
        assertFalse(results.hasErrors(), results.getMessages().toString());
        return results;
    }

    @Test
    void moderateSpeedingCostsFiveHundredAndThreePoints() throws Exception {
        DecisionModelResults results = run(violation("speed", 55, 75), driver(2));
        assertFine(results, 500, 3);
        assertEquals("No", decision(results, "Should the driver be suspended?"));
    }

    @Test
    void severeSpeedingCostsOneThousandAndSevenPoints() throws Exception {
        DecisionModelResults results = run(violation("speed", 55, 90), driver(2));
        assertFine(results, 1000, 7);
        assertEquals("No", decision(results, "Should the driver be suspended?"));
    }

    @Test
    void parkingCostsOneHundredAndOnePoint() throws Exception {
        assertFine(run(violation("parking", 0, 0), driver(0)), 100, 1);
    }

    @Test
    void drivingUnderTheInfluenceCostsOneThousandAndFivePoints() throws Exception {
        assertFine(run(violation("driving under the influence", 0, 0), driver(0)), 1000, 5);
    }

    @Test
    void reachingTwentyPointsSuspendsTheDriver() throws Exception {
        DecisionModelResults results = run(violation("speed", 55, 90), driver(13));
        assertEquals("Yes", decision(results, "Should the driver be suspended?"));
    }

    @Test
    void justUnderTwentyPointsDoesNotSuspend() throws Exception {
        DecisionModelResults results = run(violation("speed", 55, 90), driver(12));
        assertEquals("No", decision(results, "Should the driver be suspended?"));
    }

    @Test
    void repeatedEvaluationsGiveTheSameAnswer() throws Exception {
        for (int i = 0; i < 3; i++) {
            assertFine(run(violation("parking", 0, 0), driver(i)), 100, 1);
        }
    }
}
