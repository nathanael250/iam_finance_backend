package org.example.iam_charity_backend.loans.penalty.entity;

public final class PenaltyEnums {

    private PenaltyEnums() {
    }

    public enum PenaltyType {
        PERCENTAGE,
        FIXED_AMOUNT
    }

    public enum PenaltyFrequency {
        DAILY,
        WEEKLY,
        MONTHLY,
        ONCE
    }

    public enum PenaltyCalculationBase {
        OUTSTANDING_INSTALLMENT,
        OUTSTANDING_PRINCIPAL,
        OVERDUE_AMOUNT,
        LOAN_BALANCE
    }

    public enum PenaltySource {
        PRODUCT_SNAPSHOT,
        LOAN_OVERRIDE
    }

    public enum GeneratedPenaltyReason {
        LATE_REPAYMENT,
        AFTER_MATURITY
    }

    public enum GeneratedPenaltyStatus {
        OUTSTANDING,
        PARTIALLY_PAID,
        PAID,
        WAIVED,
        CANCELLED
    }
}
