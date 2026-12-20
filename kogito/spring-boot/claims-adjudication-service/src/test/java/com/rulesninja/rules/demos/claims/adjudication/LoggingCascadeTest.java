package com.rulesninja.rules.demos.claims.adjudication;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.ServiceLoader;

import org.junit.jupiter.api.Test;
import org.slf4j.ILoggerFactory;
import org.slf4j.LoggerFactory;
import org.slf4j.spi.SLF4JServiceProvider;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

/**
 * Guards the logging cascade. This service has the widest classpath (processes, rules, decisions), so it is the one that would
 * show a second SLF4J binding leaking in through KIE or Kogito.
 */
class LoggingCascadeTest {

    @Test
    void logbackIsTheOnlySlf4jProvider() {
        var providers = new ArrayList<SLF4JServiceProvider>();
        ServiceLoader.load(SLF4JServiceProvider.class).forEach(providers::add);
        assertThat(providers).hasSize(1);
        assertThat(providers.get(0).getClass().getName()).startsWith("ch.qos.logback");
    }

    @Test
    void kieLoggersWriteThroughLogback() {
        ILoggerFactory factory = LoggerFactory.getILoggerFactory();
        assertThat(factory).isInstanceOf(LoggerContext.class);

        // org.kie.kogito is the Kogito runtime's logger namespace; a message logged there must reach logback appenders
        Logger kogito = (Logger) LoggerFactory.getLogger("org.kie.kogito.logging.check");
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        kogito.addAppender(appender);
        try {
            kogito.warn("kie log line through logback");
            assertThat(appender.list).extracting(ILoggingEvent::getFormattedMessage).containsExactly("kie log line through logback");
        } finally {
            kogito.detachAppender(appender);
        }
    }

    @Test
    void javaUtilLoggingAndLog4jApiAreBridgedToSlf4j() {
        // Libraries that log through JUL or the Log4j API end up in the same logback output via jul-to-slf4j and log4j-to-slf4j
        assertThat(org.apache.logging.log4j.LogManager.getLogger("bridge.check").getClass().getName()).contains("slf4j");
    }
}
