package com.rulesninja.rules.demos.claims.management;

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
class ClaimsManagementUnitTest {

    /** What the rule engine sees: a subscriber is told about every fact added to or removed from the store. */
    private static final class Recorder implements DataProcessor<Claim> {
        final List<String> events = new ArrayList<>();
        @Override public FactHandle insert(DataHandle handle, Claim object) { events.add("insert"); return null; }
        @Override public void update(DataHandle handle, Claim object) { events.add("update"); }
        @Override public void delete(DataHandle handle) { events.add("delete"); }
    }

    @Test
    void theUnitStartsWithAStoreThatIsReadyToUse() {
        ClaimsManagementUnit unit = new ClaimsManagementUnit();
        assertNotNull(unit.getClaims());
        Recorder recorder = new Recorder();
        unit.getClaims().subscribe(recorder);
        assertTrue(recorder.events.isEmpty(), "a new store holds no facts");
    }

    @Test
    void factsAddedAndRemovedAreVisibleToTheRules() {
        ClaimsManagementUnit unit = new ClaimsManagementUnit();
        Recorder recorder = new Recorder();
        unit.getClaims().subscribe(recorder);
        Claim fact = new Claim();
        unit.getClaims().add(fact);
        unit.getClaims().remove(fact);
        assertEquals(List.of("insert", "delete"), recorder.events);
    }

    @Test
    void aSubscriberAddedLaterStillSeesFactsAlreadyInTheStore() {
        ClaimsManagementUnit unit = new ClaimsManagementUnit();
        unit.getClaims().add(new Claim());
        Recorder late = new Recorder();
        unit.getClaims().subscribe(late);
        assertEquals(List.of("insert"), late.events);
    }

    @Test
    void everyCallGetsItsOwnStore() {
        assertNotSame(new ClaimsManagementUnit().getClaims(), new ClaimsManagementUnit().getClaims());
    }

    /**
     * Kogito generates a REST endpoint for a rule unit only when its DRL names the unit and declares a query.
     * Without them the service starts, the DRL compiles, and the endpoint is silently missing.
     */
    @Test
    void theDrlNamesThisUnitAndDeclaresAQueryForTheEndpoint() throws IOException {
        String unitLine = "unit ClaimsManagementUnit;";
        try (Stream<Path> files = Files.list(Path.of("src/main/resources"))) {
            String drl = files.filter(p -> p.toString().endsWith(".drl"))
                    .map(p -> { try { return Files.readString(p); } catch (IOException e) { throw new IllegalStateException(e); } })
                    .filter(text -> text.contains(unitLine))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("no DRL under src/main/resources declares '" + unitLine + "'"));
            assertTrue(drl.lines().anyMatch(l -> l.trim().startsWith("query ")), "the DRL for ClaimsManagementUnit needs a query, or Kogito generates no endpoint");
        }
    }
}
