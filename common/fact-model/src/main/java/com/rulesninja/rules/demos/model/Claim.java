package com.rulesninja.rules.demos.model;
/** An insurance claim.  Inputs come from the claimant; fraudRisk and coveragePercentage come from the decision model; status, approvedAmount, adjusterRequired and reasons are outputs of the rules. */
public class Claim {
    private String claimId;
    private ClaimType claimType;
    private Policy policy;
    private double amountClaimed = 0;
    private int reportingDelayDays = 0;
    private int priorClaims = 0;
    private String fraudRisk;
    private double coveragePercentage = 0;
    private ClaimStatus status = ClaimStatus.PENDING;
    private double approvedAmount = 0;
    private boolean adjusterRequired = false;
    private java.util.List<String> reasons = new java.util.ArrayList<>();

    public Claim() {
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public ClaimType getClaimType() {
        return claimType;
    }

    public void setClaimType(ClaimType claimType) {
        this.claimType = claimType;
    }

    public Policy getPolicy() {
        return policy;
    }

    public void setPolicy(Policy policy) {
        this.policy = policy;
    }

    public double getAmountClaimed() {
        return amountClaimed;
    }

    public void setAmountClaimed(double amountClaimed) {
        this.amountClaimed = amountClaimed;
    }

    public int getReportingDelayDays() {
        return reportingDelayDays;
    }

    public void setReportingDelayDays(int reportingDelayDays) {
        this.reportingDelayDays = reportingDelayDays;
    }

    public int getPriorClaims() {
        return priorClaims;
    }

    public void setPriorClaims(int priorClaims) {
        this.priorClaims = priorClaims;
    }

    public String getFraudRisk() {
        return fraudRisk;
    }

    public void setFraudRisk(String fraudRisk) {
        this.fraudRisk = fraudRisk;
    }

    public double getCoveragePercentage() {
        return coveragePercentage;
    }

    public void setCoveragePercentage(double coveragePercentage) {
        this.coveragePercentage = coveragePercentage;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public double getApprovedAmount() {
        return approvedAmount;
    }

    public void setApprovedAmount(double approvedAmount) {
        this.approvedAmount = approvedAmount;
    }

    public boolean isAdjusterRequired() {
        return adjusterRequired;
    }

    public void setAdjusterRequired(boolean adjusterRequired) {
        this.adjusterRequired = adjusterRequired;
    }

    public java.util.List<String> getReasons() {
        return reasons;
    }

    public void setReasons(java.util.List<String> reasons) {
        this.reasons = reasons;
    }

    public void addReason(String reason) {
        this.reasons.add(reason);
    }

}
