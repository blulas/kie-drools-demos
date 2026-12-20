package com.rulesninja.rules.demos.claims.adjudication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import io.quarkus.test.junit.QuarkusTest;

/** The KIE libraries log through slf4j; the only binding on the classpath must be the one into Quarkus (JBoss Log Manager). */
@QuarkusTest
class LoggingBindingTest {

    @Test
    void slf4jIsBoundToJBossLogManager() {
        Class<?> binding = LoggerFactory.getILoggerFactory().getClass();
        assertTrue(binding.getProtectionDomain().getCodeSource().getLocation().toString().contains("slf4j-jboss-logmanager"),
            "slf4j is bound to " + binding.getName());
        assertEquals("org.jboss.logmanager.LogManager", java.util.logging.LogManager.getLogManager().getClass().getName());
    }
}
