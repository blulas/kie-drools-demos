package com.rulesninja.rules.demos.model;
/** A debit transaction the bank must approve or decline. */
public class BankTransaction {
    private String transactionId;
    private TransactionType transactionType;
    private double amount = 0;

    public BankTransaction() {
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

}
