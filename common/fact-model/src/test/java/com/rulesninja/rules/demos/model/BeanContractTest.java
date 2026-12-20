package com.rulesninja.rules.demos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Every fact class is a JavaBean that DRL, DMN, Jackson and the BPMN data mappings all read and write by property name.
 * A getter and a setter that disagree on type (for example a double getter next to an int setter) makes the property
 * read-only for some of those tools, so this test checks the contract once for the whole model.
 */
class BeanContractTest {

    private static final List<Class<?>> FACTS = List.of(
            Account.class, BankTransaction.class, BankingCustomer.class, Claim.class, CustomerProfile.class,
            Deposit.class, Driver.class, Fine.class, Policy.class, Violation.class);

    private static final Map<Class<?>, Object> SAMPLES = Map.ofEntries(
            Map.entry(String.class, "sample"),
            Map.entry(int.class, 7),
            Map.entry(double.class, 12.5),
            Map.entry(boolean.class, true),
            Map.entry(Date.class, new Date(0)),
            Map.entry(List.class, List.of("one")),
            Map.entry(AccountType.class, AccountType.SAVINGS),
            Map.entry(ClaimStatus.class, ClaimStatus.APPROVED),
            Map.entry(ClaimType.class, ClaimType.HOME),
            Map.entry(DepositType.class, DepositType.Cash),
            Map.entry(TransactionType.class, TransactionType.TRANSFER),
            Map.entry(BankingCustomer.class, new BankingCustomer("1", "Doe", "Jane", 30)),
            Map.entry(Policy.class, new Policy()));

    @TestFactory
    Stream<DynamicTest> everyPropertyHasAMatchingGetterAndSetter() {
        return FACTS.stream().map(type -> DynamicTest.dynamicTest(type.getSimpleName(), () -> checkType(type)));
    }

    private void checkType(Class<?> type) throws Exception {
        for (PropertyDescriptor property : properties(type)) {
            String name = type.getSimpleName() + "." + property.getName();
            Method getter = property.getReadMethod();
            assertNotNull(getter, name + " has no getter");
            Method setter = property.getWriteMethod();
            assertNotNull(setter, name + " has no usable setter (getter type " + getter.getReturnType().getSimpleName()
                    + ", setter parameter types: " + setterParameterTypes(type, property.getName()) + ")");
            assertEquals(getter.getReturnType(), setter.getParameterTypes()[0], name + ": getter and setter types differ");

            Object sample = SAMPLES.get(getter.getReturnType());
            assertNotNull(sample, "add a sample value for " + getter.getReturnType() + " to SAMPLES (" + name + ")");
            Object bean = type.getDeclaredConstructor().newInstance();
            setter.invoke(bean, sample);
            assertEquals(sample, getter.invoke(bean), name + " does not round-trip");
        }
    }

    private static PropertyDescriptor[] properties(Class<?> type) throws IntrospectionException {
        return Arrays.stream(Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors()).toArray(PropertyDescriptor[]::new);
    }

    private static String setterParameterTypes(Class<?> type, String property) {
        String setterName = "set" + Character.toUpperCase(property.charAt(0)) + property.substring(1);
        return Arrays.stream(type.getMethods()).filter(m -> m.getName().equals(setterName))
                .map(m -> m.getParameterTypes()[0].getSimpleName()).toList().toString();
    }

    @org.junit.jupiter.api.Test
    void everyFactClassIsCoveredByThisTest() throws Exception {
        // A new fact class added to the model without joining FACTS would silently skip the contract check
        java.nio.file.Path classes = java.nio.file.Path.of("target/classes/com/rulesninja/rules/demos/model");
        try (Stream<java.nio.file.Path> files = java.nio.file.Files.list(classes)) {
            List<String> beans = files.map(f -> f.getFileName().toString())
                    .filter(n -> n.endsWith(".class") && !n.contains("$"))
                    .map(n -> n.substring(0, n.length() - ".class".length()))
                    .filter(n -> !isEnum(n))
                    .sorted().toList();
            List<String> covered = FACTS.stream().map(Class::getSimpleName).sorted().toList();
            assertEquals(covered, beans, "fact classes missing from FACTS");
        }
    }

    private static boolean isEnum(String simpleName) {
        try {
            return Class.forName("com.rulesninja.rules.demos.model." + simpleName).isEnum();
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }
}
