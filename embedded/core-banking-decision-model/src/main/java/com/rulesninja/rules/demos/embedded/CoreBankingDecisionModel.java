package com.rulesninja.rules.demos.embedded;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.rulesninja.rules.demos.model.Account;
import com.rulesninja.rules.demos.model.BankTransaction;
import com.rulesninja.rules.demos.model.CustomerProfile;
import com.rulesninja.rules.engine.adaptors.DecisionModelAdaptor;
import com.rulesninja.rules.engine.adaptors.model.DecisionModelResults;

/**
 * Evaluates the Core Banking decision model (src/main/resources/CoreBanking.dmn): customer tier, monthly fee,
 * overdraft limit, available funds and the decision on a transaction.
 *
 * The DMN input types are plain structures of strings and numbers, so the fact-model objects are handed over as maps
 * of exactly the fields the model declares.  Enums become their names, which is what FEEL compares against.
 */
public class CoreBankingDecisionModel extends DecisionModelAdaptor {

    private static final String DECISION_MODEL_NAME = "core-banking-decision-model";

    public DecisionModelResults processTransaction(Account account, CustomerProfile customer, BankTransaction transaction) throws Exception {

        // The keys are the DMN input data names
        Map<String, Object> facts = new HashMap<>();
        facts.put("Account", accountInput(account));
        facts.put("Customer", customerInput(customer));
        facts.put("Transaction", transactionInput(transaction));

        return execute(DECISION_MODEL_NAME, facts);
    }

    static Map<String, Object> accountInput(Account account) {
        Objects.requireNonNull(account.getAccountType(), "account.accountType is required: fees and overdraft depend on it");
        Map<String, Object> input = new HashMap<>();
        input.put("accountType", account.getAccountType().name());
        input.put("balance", account.getBalance());
        return input;
    }

    static Map<String, Object> customerInput(CustomerProfile customer) {
        Map<String, Object> input = new HashMap<>();
        input.put("creditScore", customer.getCreditScore());
        input.put("yearsWithBank", customer.getYearsWithBank());
        input.put("monthlyIncome", customer.getMonthlyIncome());
        return input;
    }

    static Map<String, Object> transactionInput(BankTransaction transaction) {
        Objects.requireNonNull(transaction.getTransactionType(), "transaction.transactionType is required: the review rule depends on it");
        Map<String, Object> input = new HashMap<>();
        input.put("transactionType", transaction.getTransactionType().name());
        input.put("amount", transaction.getAmount());
        return input;
    }
}
