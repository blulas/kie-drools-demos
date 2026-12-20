package com.rulesninja.rules.demos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;

import org.junit.jupiter.api.Test;

class TrafficModelTest {

    @Test
    void driverToStringShowsTheScoringFields() {
        Driver driver = new Driver();
        driver.setName("Sam");
        driver.setAge(22);
        driver.setState("TX");
        driver.setCity("Austin");
        driver.setPoints(4);
        String text = driver.toString();
        assertTrue(text.contains("name=Sam") && text.contains("points=4") && text.contains("state=TX"), text);
    }

    @Test
    void fineUsesLowerCaseDecisionNames() throws Exception {
        // The Traffic Violation decision model returns { amount, points }. A capitalised name here once made the
        // suspension decision always answer "No", so the property names are pinned.
        assertEquals("amount", java.beans.Introspector.getBeanInfo(Fine.class, Object.class).getPropertyDescriptors()[0].getName());
        Fine fine = new Fine();
        fine.setAmount(500);
        fine.setPoints(3);
        assertEquals("[fine amount=500, points=3]", fine.toString());
    }

    @Test
    void violationToStringShowsCodeDateAndType() {
        Violation violation = new Violation();
        violation.setCode("S-01");
        violation.setType("speed");
        violation.setDate(new Date(0));
        violation.setSpeedLimit(55);
        violation.setActualSpeed(80);
        assertTrue(violation.toString().contains("code=S-01") && violation.toString().contains("type=speed"));
        assertEquals(25, violation.getActualSpeed() - violation.getSpeedLimit());
    }
}
