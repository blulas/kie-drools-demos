package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.BankingCustomer;
import com.rulesninja.rules.demos.model.Deposit;
import com.rulesninja.rules.demos.model.DepositType;
import com.rulesninja.rules.engine.adaptors.model.RuleResults;

class BankingDepositRulesTest {

    private static final double MAX_AVAILABLE = 5000;

    private final BankingDepositRules rules = new BankingDepositRules();
    private final BankingCustomer customer = new BankingCustomer("1001", "Doe", "Jane", 41);

    private Deposit deposit(DepositType type, double amount) {
        return new Deposit(type, amount, MAX_AVAILABLE, customer);
    }

    private void assertOutcome(Deposit d, double available, double onHold, int days) {
        assertEquals(available, d.getAmountAvailable(), 0.001, "amount available");
        assertEquals(onHold, d.getAmountOnHold(), 0.001, "amount on hold");
        assertEquals(days, d.getNumberOfDaysOnHold(), 0.001, "days on hold");
    }

    @Test
    void smallPersonalCheckIsHeldForThreeDays() throws Exception {
        Deposit d = deposit(DepositType.PersonalCheck, 400);
        RuleResults results = rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 0, 400, 3);
        assertTrue(results.getRulesFired().contains("Small Personal Check Deposit"));
    }

    @Test
    void largePersonalCheckIsHeldForFiveDays() throws Exception {
        Deposit d = deposit(DepositType.PersonalCheck, 2500);
        RuleResults results = rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 0, 2500, 5);
        assertTrue(results.getRulesFired().contains("Large Personal Check Deposit"));
    }

    @Test
    void personalCheckAtTheFiveHundredBoundaryIsStillSmall() throws Exception {
        Deposit d = deposit(DepositType.PersonalCheck, 500);
        rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 0, 500, 3);
    }

    @Test
    void cashIsAvailableImmediately() throws Exception {
        Deposit d = deposit(DepositType.Cash, 12000);
        RuleResults results = rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 12000, 0, 0);
        assertTrue(results.getRulesFired().contains("Cash Deposit"));
    }

    @Test
    void payrollCheckIsAvailableImmediately() throws Exception {
        Deposit d = deposit(DepositType.PayrollCheck, 3200);
        RuleResults results = rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 3200, 0, 0);
        assertTrue(results.getRulesFired().contains("Payroll Check Deposit"));
    }

    @Test
    void wireTransferBelowTheMaximumIsAvailableWithOneDayHold() throws Exception {
        Deposit d = deposit(DepositType.WireTransfer, 4000);
        rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 4000, 0, 1);
    }

    @Test
    void wireTransferOverTheMaximumHoldsTheExcess() throws Exception {
        Deposit d = deposit(DepositType.WireTransfer, 8000);
        RuleResults results = rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 5000, 3000, 1);
        assertTrue(results.getRulesFired().contains("Deposit Over Max Availability Amount"));
    }

    @Test
    void officialCheckBelowTheMaximumIsAvailable() throws Exception {
        Deposit d = deposit(DepositType.OfficialCheck, 5000);
        rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 5000, 0, 0);
    }

    @Test
    void directDepositOverTheMaximumHoldsTheExcessWithoutDelay() throws Exception {
        Deposit d = deposit(DepositType.DirectDeposit, 7500);
        rules.processDeposit(MAX_AVAILABLE, d);
        assertOutcome(d, 5000, 2500, 0);
    }

    @Test
    void severalDepositsAreEvaluatedIndependently() throws Exception {
        Deposit cash = deposit(DepositType.Cash, 100);
        Deposit check = deposit(DepositType.PersonalCheck, 900);
        RuleResults results = rules.processDeposits(MAX_AVAILABLE, List.of(cash, check));
        assertOutcome(cash, 100, 0, 0);
        assertOutcome(check, 0, 900, 5);
        assertEquals(2, results.getFacts().size());
    }

    @Test
    void everyDepositGetsAUniqueTransactionId() throws Exception {
        Deposit a = deposit(DepositType.Cash, 1);
        Deposit b = deposit(DepositType.Cash, 1);
        rules.processDeposits(MAX_AVAILABLE, List.of(a, b));
        assertTrue(a.getId() != null && b.getId() != null && !a.getId().equals(b.getId()));
    }
}
