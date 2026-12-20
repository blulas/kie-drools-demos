package com.rulesninja.rules.demos.model;
/** An insurance policy.  The tier is BASIC, STANDARD or PREMIUM. */
public class Policy {
    private String policyNumber;
    private String tier = "STANDARD";
    private boolean active = true;
    private int policyAgeDays = 0;
    private double coverageLimit = 0;
    private double deductible = 0;

    public Policy() {
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getPolicyAgeDays() {
        return policyAgeDays;
    }

    public void setPolicyAgeDays(int policyAgeDays) {
        this.policyAgeDays = policyAgeDays;
    }

    public double getCoverageLimit() {
        return coverageLimit;
    }

    public void setCoverageLimit(double coverageLimit) {
        this.coverageLimit = coverageLimit;
    }

    public double getDeductible() {
        return deductible;
    }

    public void setDeductible(double deductible) {
        this.deductible = deductible;
    }

}
