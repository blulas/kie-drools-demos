package com.rulesninja.rules.demos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class BankingModelTest {

    @Test
    void newBankingFactsStartAtZero() {
        assertEquals(0, new Account().getBalance());
        assertEquals(0, new BankTransaction().getAmount());
        CustomerProfile profile = new CustomerProfile();
        assertEquals(0, profile.getCreditScore());
        assertEquals(0, profile.getYearsWithBank());
        assertEquals(0, profile.getMonthlyIncome());
    }

    @Test
    void customerConstructorAndToString() {
        BankingCustomer customer = new BankingCustomer("ACC-1", "Doe", "Jane", 41);
        assertEquals("ACC-1", customer.getAccountNumber());
        assertEquals(41, customer.getAge());
        assertTrue(customer.toString().contains("lastName=Doe") && customer.toString().contains("age=41"));
    }

    @Test
    void depositTypesAreTheOnesTheRulesKnow() {
        assertEquals(List.of("Cash", "PersonalCheck", "PayrollCheck", "OfficialCheck", "DirectDeposit", "WireTransfer"),
                Arrays.stream(DepositType.values()).map(Enum::name).toList());
    }

    @Test
    void bankEnumsMatchTheCoreBankingModel() {
        assertEquals(List.of("CHECKING", "SAVINGS", "MONEY_MARKET"), Arrays.stream(AccountType.values()).map(Enum::name).toList());
        assertEquals(List.of("WITHDRAWAL", "TRANSFER", "PAYMENT"), Arrays.stream(TransactionType.values()).map(Enum::name).toList());
    }
}
