package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.BankingCustomer;
import com.rulesninja.rules.demos.model.Deposit;
import com.rulesninja.rules.demos.model.DepositType;
import com.rulesninja.rules.engine.adaptors.model.RuleResults;

class BankingDepositWrapperTest {

    private final BankingDepositRules rules = new BankingDepositRules();
    private final BankingCustomer customer = new BankingCustomer("1001", "Doe", "Jane", 41);

    @Test
    void theMaximumAvailabilityOfTheCallReplacesWhateverTheDepositCarried() throws Exception {
        Deposit deposit = new Deposit(DepositType.WireTransfer, 9000, 1, customer);
        rules.processDeposit(5000, deposit);
        assertEquals(5000, deposit.getMaxAvailabilityAmount());
        assertEquals(5000, deposit.getAmountAvailable(), 0.001, "the wire rule used the maximum of the call");
        assertEquals(4000, deposit.getAmountOnHold(), 0.001);
    }

    @Test
    void everyDepositGetsAnIdAndTheResultReturnsTheSameInstances() throws Exception {
        Deposit a = new Deposit(DepositType.Cash, 10, 0, customer);
        Deposit b = new Deposit(DepositType.Cash, 20, 0, customer);
        RuleResults results = rules.processDeposits(5000, List.of(a, b));
        assertNotNull(a.getId());
        assertNotNull(b.getId());
        assertNotEquals(a.getId(), b.getId());
        assertEquals(Set.of(a, b), new HashSet<>(results.getFacts()));
    }

    @Test
    void anEmptyBatchFiresNothing() throws Exception {
        RuleResults results = rules.processDeposits(5000, new ArrayList<>());
        assertEquals(0, results.getFiredRuleCount());
        assertTrue(results.getFacts().isEmpty());
    }

    @Test
    void theSameDepositProcessedTwiceGetsANewIdEachTime() throws Exception {
        Deposit deposit = new Deposit(DepositType.Cash, 10, 0, customer);
        rules.processDeposit(5000, deposit);
        String first = deposit.getId();
        rules.processDeposit(5000, deposit);
        assertNotEquals(first, deposit.getId());
    }

    @Test
    void aLargeBatchIsEvaluatedIndependently() throws Exception {
        List<Deposit> deposits = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            deposits.add(new Deposit(i % 2 == 0 ? DepositType.Cash : DepositType.PersonalCheck, 100, 0, customer));
        }
        rules.processDeposits(5000, deposits);
        for (int i = 0; i < deposits.size(); i++) {
            Deposit d = deposits.get(i);
            if (i % 2 == 0) {
                assertEquals(0, d.getNumberOfDaysOnHold(), "cash " + i);
                assertEquals(100, d.getAmountAvailable(), 0.001, "cash " + i);
            } else {
                assertEquals(3, d.getNumberOfDaysOnHold(), "check " + i);
                assertEquals(100, d.getAmountOnHold(), 0.001, "check " + i);
            }
        }
    }
}
