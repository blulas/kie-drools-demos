package com.rulesninja.rules.demos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DepositTest {

    @Test
    void outputsStartAtZero() {
        Deposit deposit = new Deposit();
        assertEquals(0, deposit.getAmountAvailable());
        assertEquals(0, deposit.getAmountOnHold());
        assertEquals(0, deposit.getNumberOfDaysOnHold());
        assertNull(deposit.getId());
    }

    @Test
    void constructorSetsTheInputsOnly() {
        BankingCustomer customer = new BankingCustomer("123", "Doe", "Jane", 41);
        Deposit deposit = new Deposit(DepositType.PersonalCheck, 750.0, 500.0, customer);

        assertEquals(DepositType.PersonalCheck, deposit.getType());
        assertEquals(750.0, deposit.getAmount());
        assertEquals(500.0, deposit.getMaxAvailabilityAmount());
        assertEquals(customer, deposit.getCustomer());
        assertEquals(0, deposit.getAmountAvailable(), "outputs belong to the rules, not to the constructor");
    }

    @Test
    void daysOnHoldIsAWholeNumber() throws Exception {
        // The REST payload and the DRL both treat days as an integer: 3, not 3.0
        assertEquals(int.class, Deposit.class.getMethod("getNumberOfDaysOnHold").getReturnType());
        Deposit deposit = new Deposit();
        deposit.setNumberOfDaysOnHold(5);
        assertEquals(5, deposit.getNumberOfDaysOnHold());
    }

    @Test
    void toStringNamesTheMoneyFields() {
        Deposit deposit = new Deposit(DepositType.Cash, 100, 100, null);
        deposit.setId("d1");
        String text = deposit.toString();
        assertTrue(text.contains("id=d1") && text.contains("type=Cash") && text.contains("amount=100.0"), text);
    }
}
