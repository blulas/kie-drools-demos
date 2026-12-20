package com.rulesninja.rules.demos.model;
/** What the bank knows about a customer when deciding on fees, limits and transactions. */
public class CustomerProfile {
    private String customerId;
    private int creditScore = 0;
    private int yearsWithBank = 0;
    private double monthlyIncome = 0;

    public CustomerProfile() {
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(int creditScore) {
        this.creditScore = creditScore;
    }

    public int getYearsWithBank() {
        return yearsWithBank;
    }

    public void setYearsWithBank(int yearsWithBank) {
        this.yearsWithBank = yearsWithBank;
    }

    public double getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(double monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

}
