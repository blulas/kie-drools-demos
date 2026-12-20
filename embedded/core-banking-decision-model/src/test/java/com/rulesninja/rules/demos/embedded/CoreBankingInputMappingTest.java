package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.Account;
import com.rulesninja.rules.demos.model.AccountType;
import com.rulesninja.rules.demos.model.BankTransaction;
import com.rulesninja.rules.demos.model.CustomerProfile;
import com.rulesninja.rules.demos.model.TransactionType;

class CoreBankingInputMappingTest {

    @Test
    void accountIsFlattenedWithTheTypeByName() {
        Account account = new Account();
        account.setAccountNumber("ACC-1");
        account.setAccountType(AccountType.MONEY_MARKET);
        account.setBalance(2500.75);
        Map<String, Object> input = CoreBankingDecisionModel.accountInput(account);
        assertEquals(Set.of("accountType", "balance"), input.keySet(), "the account number is not a decision input");
        assertEquals("MONEY_MARKET", input.get("accountType"));
        assertEquals(2500.75, ((Number) input.get("balance")).doubleValue());
    }

    @Test
    void customerKeepsEveryScoringField() {
        CustomerProfile customer = new CustomerProfile();
        customer.setCustomerId("C-1");
        customer.setCreditScore(712);
        customer.setYearsWithBank(4);
        customer.setMonthlyIncome(5200);
        Map<String, Object> input = CoreBankingDecisionModel.customerInput(customer);
        assertEquals(Set.of("creditScore", "yearsWithBank", "monthlyIncome"), input.keySet());
        assertEquals(712, ((Number) input.get("creditScore")).intValue());
        assertEquals(4, ((Number) input.get("yearsWithBank")).intValue());
        assertEquals(5200, ((Number) input.get("monthlyIncome")).doubleValue());
    }

    @Test
    void transactionIsFlattenedWithTheTypeByName() {
        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId("T-1");
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(90);
        Map<String, Object> input = CoreBankingDecisionModel.transactionInput(transaction);
        assertEquals(Set.of("transactionType", "amount"), input.keySet());
        assertEquals("TRANSFER", input.get("transactionType"));
    }

    @Test
    void aMissingAccountTypeIsRejectedWithAClearMessage() {
        NullPointerException e = assertThrows(NullPointerException.class, () -> CoreBankingDecisionModel.accountInput(new Account()));
        assertTrue(e.getMessage().contains("account.accountType"), e.getMessage());
    }

    @Test
    void aMissingTransactionTypeIsRejectedWithAClearMessage() {
        NullPointerException e = assertThrows(NullPointerException.class, () -> CoreBankingDecisionModel.transactionInput(new BankTransaction()));
        assertTrue(e.getMessage().contains("transaction.transactionType"), e.getMessage());
    }

    @Test
    void aCustomerWithNoHistoryIsStillAValidInput() {
        // Zero defaults are real values for the decision tables, so they must be passed through, not dropped
        Map<String, Object> input = CoreBankingDecisionModel.customerInput(new CustomerProfile());
        assertEquals(0, ((Number) input.get("creditScore")).intValue());
        assertEquals(3, input.size());
    }
}
