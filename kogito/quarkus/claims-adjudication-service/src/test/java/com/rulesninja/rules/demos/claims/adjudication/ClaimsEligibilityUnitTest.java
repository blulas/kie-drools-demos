package com.rulesninja.rules.demos.claims.adjudication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.drools.ruleunits.api.DataHandle;
import org.drools.ruleunits.api.DataProcessor;
import org.junit.jupiter.api.Test;
import org.kie.api.runtime.rule.FactHandle;

import com.rulesninja.rules.demos.model.Claim;

/** Plain unit tests for the rule unit: no container is started. */
class ClaimsEligibilityUnitTest {

    /** What the rule engine sees: a subscriber is told about every fact added to or removed from the store. */
    private static final class Recorder implements DataProcessor<Claim> {
        final List<String> events = new ArrayList<>();
        @Override public FactHandle insert(DataHandle handle, Claim object) { events.add("insert"); return null; }
        @Override public void update(DataHandle handle, Claim object) { events.add("update"); }
        @Override public void delete(DataHandle handle) { events.add("delete"); }
    }

    @Test
    void theUnitStartsWithAStoreThatIsReadyToUse() {
        ClaimsEligibilityUnit unit = new ClaimsEligibilityUnit();
        assertNotNull(unit.getClaims());
        Recorder recorder = new Recorder();
        unit.getClaims().subscribe(recorder);
        assertTrue(recorder.events.isEmpty(), "a new store holds no facts");
    }

    @Test
    void factsAddedAndRemovedAreVisibleToTheRules() {
        ClaimsEligibilityUnit unit = new ClaimsEligibilityUnit();
        Recorder recorder = new Recorder();
        unit.getClaims().subscribe(recorder);
        Claim fact = new Claim();
        unit.getClaims().add(fact);
        unit.getClaims().remove(fact);
        assertEquals(List.of("insert", "delete"), recorder.events);
    }

    @Test
    void aSubscriberAddedLaterStillSeesFactsAlreadyInTheStore() {
        ClaimsEligibilityUnit unit = new ClaimsEligibilityUnit();
        unit.getClaims().add(new Claim());
        Recorder late = new Recorder();
        unit.getClaims().subscribe(late);
        assertEquals(List.of("insert"), late.events);
    }

    @Test
    void everyCallGetsItsOwnStore() {
        assertNotSame(new ClaimsEligibilityUnit().getClaims(), new ClaimsEligibilityUnit().getClaims());
    }

    /**
     * This unit is called by the BPMN process through a business rule task, so it needs no query and no REST endpoint:
     * the DRL names the unit, and the process names the same unit by its full class name.
     */
    @Test
    void theDrlNamesThisUnitAndTheProcessCallsIt() throws IOException {
        try (Stream<Path> files = Files.list(Path.of("src/main/resources"))) {
            List<Path> resources = files.toList();
            assertTrue(resources.stream().filter(p -> p.toString().endsWith(".drl")).anyMatch(p -> read(p).contains("unit ClaimsEligibilityUnit;")),
                    "no DRL under src/main/resources declares 'unit ClaimsEligibilityUnit;'");
            assertTrue(resources.stream().filter(p -> p.toString().endsWith(".bpmn")).anyMatch(p -> read(p).contains("com.rulesninja.rules.demos.claims.adjudication.ClaimsEligibilityUnit")),
                    "no BPMN business rule task references com.rulesninja.rules.demos.claims.adjudication.ClaimsEligibilityUnit");
        }
    }

    private static String read(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
