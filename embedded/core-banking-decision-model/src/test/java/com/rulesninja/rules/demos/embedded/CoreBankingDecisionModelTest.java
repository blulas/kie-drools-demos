package com.rulesninja.rules.demos.embedded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.rulesninja.rules.demos.model.Account;
import com.rulesninja.rules.demos.model.AccountType;
import com.rulesninja.rules.demos.model.BankTransaction;
import com.rulesninja.rules.demos.model.CustomerProfile;
import com.rulesninja.rules.demos.model.TransactionType;
import com.rulesninja.rules.engine.adaptors.model.DecisionModelResults;

class CoreBankingDecisionModelTest {

    private final CoreBankingDecisionModel model = new CoreBankingDecisionModel();

    private static Account account(AccountType type, double balance) {
        Account a = new Account();
        a.setAccountNumber("A-1");
        a.setAccountType(type);
        a.setBalance(balance);
        return a;
    }

    private static CustomerProfile customer(int creditScore, int yearsWithBank) {
        CustomerProfile c = new CustomerProfile();
        c.setCustomerId("CU-1");
        c.setCreditScore(creditScore);
        c.setYearsWithBank(yearsWithBank);
        c.setMonthlyIncome(6000);
        return c;
    }

    private static BankTransaction transaction(TransactionType type, double amount) {
        BankTransaction t = new BankTransaction();
        t.setTransactionId("T-1");
        t.setTransactionType(type);
        t.setAmount(amount);
        return t;
    }

    private DecisionModelResults run(Account a, CustomerProfile c, BankTransaction t) throws Exception {
        DecisionModelResults results = model.processTransaction(a, c, t);
        assertFalse(results.hasErrors(), results.getMessages().toString());
        return results;
    }

    private static Object decision(DecisionModelResults results, String name) {
        return results.getResults().stream()
            .filter(r -> r.getDecision().equals(name))
            .findFirst().orElseThrow().getResult();
    }

    private static void assertNumber(double expected, Object actual, String what) {
        assertEquals(0, BigDecimal.valueOf(expected).compareTo((BigDecimal) actual), what + ": " + actual);
    }

    private static final BankTransaction SMALL = transaction(TransactionType.PAYMENT, 100);

    // ---- Customer Tier ----

    @Test
    void aBalanceOfFiftyThousandIsGold() throws Exception {
        assertEquals("GOLD", decision(run(account(AccountType.CHECKING, 50000), customer(600, 0), SMALL), "Customer Tier"));
    }

    @Test
    void tenYearsAndAHighCreditScoreIsGold() throws Exception {
        assertEquals("GOLD", decision(run(account(AccountType.CHECKING, 100), customer(750, 10), SMALL), "Customer Tier"));
    }

    @Test
    void threeYearsAFiveThousandBalanceAndGoodCreditIsSilver() throws Exception {
        assertEquals("SILVER", decision(run(account(AccountType.CHECKING, 5000), customer(650, 3), SMALL), "Customer Tier"));
        assertEquals("SILVER", decision(run(account(AccountType.CHECKING, 5000), customer(600, 3), SMALL), "Customer Tier"));
    }

    @Test
    void creditScoreBelowSixHundredIsNotSilver() throws Exception {
        assertEquals("STANDARD", decision(run(account(AccountType.CHECKING, 5000), customer(599, 3), SMALL), "Customer Tier"));
    }

    @Test
    void everyoneElseIsStandard() throws Exception {
        assertEquals("STANDARD", decision(run(account(AccountType.CHECKING, 4999), customer(650, 3), SMALL), "Customer Tier"));
        assertEquals("STANDARD", decision(run(account(AccountType.CHECKING, 100), customer(500, 1), SMALL), "Customer Tier"));
    }

    // ---- Monthly Fee: account type x tier ----

    @Test
    void checkingFeesFallWithTheTier() throws Exception {
        assertNumber(0, decision(run(account(AccountType.CHECKING, 60000), customer(600, 0), SMALL), "Monthly Fee"), "gold");
        assertNumber(5, decision(run(account(AccountType.CHECKING, 6000), customer(700, 4), SMALL), "Monthly Fee"), "silver");
        assertNumber(12, decision(run(account(AccountType.CHECKING, 100), customer(500, 1), SMALL), "Monthly Fee"), "standard");
    }

    @Test
    void savingsFees() throws Exception {
        assertNumber(0, decision(run(account(AccountType.SAVINGS, 60000), customer(600, 0), SMALL), "Monthly Fee"), "gold");
        assertNumber(0, decision(run(account(AccountType.SAVINGS, 6000), customer(700, 4), SMALL), "Monthly Fee"), "silver");
        assertNumber(3, decision(run(account(AccountType.SAVINGS, 100), customer(500, 1), SMALL), "Monthly Fee"), "standard");
    }

    @Test
    void moneyMarketFees() throws Exception {
        assertNumber(0, decision(run(account(AccountType.MONEY_MARKET, 60000), customer(600, 0), SMALL), "Monthly Fee"), "gold");
        assertNumber(10, decision(run(account(AccountType.MONEY_MARKET, 6000), customer(700, 4), SMALL), "Monthly Fee"), "silver");
        assertNumber(20, decision(run(account(AccountType.MONEY_MARKET, 100), customer(500, 1), SMALL), "Monthly Fee"), "standard");
    }

    // ---- Overdraft Limit ----

    @Test
    void onlyCheckingAccountsHaveAnOverdraft() throws Exception {
        assertNumber(0, decision(run(account(AccountType.SAVINGS, 60000), customer(800, 12), SMALL), "Overdraft Limit"), "savings");
        assertNumber(0, decision(run(account(AccountType.MONEY_MARKET, 60000), customer(800, 12), SMALL), "Overdraft Limit"), "money market");
    }

    @Test
    void goldCheckingWithCreditOfSevenHundredGetsFiveThousand() throws Exception {
        assertNumber(5000, decision(run(account(AccountType.CHECKING, 60000), customer(700, 5), SMALL), "Overdraft Limit"), "gold, 700");
    }

    @Test
    void goldCheckingBelowSevenHundredGetsTwoThousand() throws Exception {
        assertNumber(2000, decision(run(account(AccountType.CHECKING, 60000), customer(699, 5), SMALL), "Overdraft Limit"), "gold, 699");
    }

    @Test
    void silverCheckingGetsOneThousand() throws Exception {
        assertNumber(1000, decision(run(account(AccountType.CHECKING, 6000), customer(650, 4), SMALL), "Overdraft Limit"), "silver, 650");
    }

    @Test
    void silverCheckingWithCreditBelowSixFiftyGetsFiveHundred() throws Exception {
        assertNumber(500, decision(run(account(AccountType.CHECKING, 6000), customer(620, 4), SMALL), "Overdraft Limit"), "silver, 620");
    }

    @Test
    void standardCheckingHasNoOverdraft() throws Exception {
        assertNumber(0, decision(run(account(AccountType.CHECKING, 100), customer(500, 1), SMALL), "Overdraft Limit"), "standard");
    }

    // ---- Available Funds ----

    @Test
    void availableFundsAreTheBalancePlusTheOverdraft() throws Exception {
        assertNumber(61000 + 0, decision(run(account(AccountType.SAVINGS, 61000), customer(700, 5), SMALL), "Available Funds"), "savings");
        assertNumber(60000 + 5000, decision(run(account(AccountType.CHECKING, 60000), customer(700, 5), SMALL), "Available Funds"), "gold checking");
    }

    // ---- Transaction Decision ----

    @Test
    void aTransactionOverTheAvailableFundsIsDeclined() throws Exception {
        // standard checking, no overdraft: 100 available, 150 requested
        assertEquals("DECLINE", decision(run(account(AccountType.CHECKING, 100), customer(500, 1), transaction(TransactionType.WITHDRAWAL, 150)), "Transaction Decision"));
    }

    @Test
    void overdraftFundsMakeAnOtherwiseDeclinedTransactionPossible() throws Exception {
        // gold checking: 1,000 balance, plus 5,000 overdraft; a 3,000 withdrawal is approved
        assertEquals("APPROVE", decision(run(account(AccountType.CHECKING, 52000), customer(700, 5), transaction(TransactionType.WITHDRAWAL, 3000)), "Transaction Decision"));
    }

    @Test
    void aTransactionOfTenThousandOrMoreGoesToReview() throws Exception {
        assertEquals("REVIEW", decision(run(account(AccountType.CHECKING, 60000), customer(700, 5), transaction(TransactionType.PAYMENT, 10000)), "Transaction Decision"));
    }

    @Test
    void aLargeTransferFromAStandardCustomerGoesToReview() throws Exception {
        assertEquals("REVIEW", decision(run(account(AccountType.SAVINGS, 8000), customer(500, 1), transaction(TransactionType.TRANSFER, 5001)), "Transaction Decision"));
    }

    @Test
    void aLargeTransferFromAGoldCustomerIsApproved() throws Exception {
        assertEquals("APPROVE", decision(run(account(AccountType.SAVINGS, 60000), customer(500, 1), transaction(TransactionType.TRANSFER, 5001)), "Transaction Decision"));
    }

    @Test
    void anOrdinaryTransactionIsApproved() throws Exception {
        assertEquals("APPROVE", decision(run(account(AccountType.CHECKING, 2000), customer(600, 2), transaction(TransactionType.PAYMENT, 250)), "Transaction Decision"));
    }

    @Test
    void aLargePaymentFromAStandardCustomerIsNotReviewedBelowTenThousand() throws Exception {
        assertEquals("APPROVE", decision(run(account(AccountType.SAVINGS, 8000), customer(500, 1), transaction(TransactionType.PAYMENT, 5001)), "Transaction Decision"));
    }

    @Test
    void everyDecisionIsReturned() throws Exception {
        DecisionModelResults results = run(account(AccountType.CHECKING, 2000), customer(600, 2), SMALL);
        assertEquals(5, results.getResults().size());
    }
}
