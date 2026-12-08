
package com.learneo.dto;

import java.math.BigDecimal;

public class AdminPaymentStatsResponse {

    private long totalPayments;
    private long successfulPayments;
    private long pendingPayments;
    private long failedPayments;
    private BigDecimal totalSuccessfulAmount;

    public long getTotalPayments() {
        return totalPayments;
    }

    public void setTotalPayments(long totalPayments) {
        this.totalPayments = totalPayments;
    }

    public long getSuccessfulPayments() {
        return successfulPayments;
    }

    public void setSuccessfulPayments(long successfulPayments) {
        this.successfulPayments = successfulPayments;
    }

    public long getPendingPayments() {
        return pendingPayments;
    }

    public void setPendingPayments(long pendingPayments) {
        this.pendingPayments = pendingPayments;
    }

    public long getFailedPayments() {
        return failedPayments;
    }

    public void setFailedPayments(long failedPayments) {
        this.failedPayments = failedPayments;
    }

    public BigDecimal getTotalSuccessfulAmount() {
        return totalSuccessfulAmount;
    }

    public void setTotalSuccessfulAmount(BigDecimal totalSuccessfulAmount) {
        this.totalSuccessfulAmount = totalSuccessfulAmount;
    }
}
