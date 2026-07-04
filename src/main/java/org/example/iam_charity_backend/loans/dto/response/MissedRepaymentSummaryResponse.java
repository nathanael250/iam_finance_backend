package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MissedRepaymentSummaryResponse {

    private Integer daysThreshold;
    private Integer totalInstallmentsWithinThreshold;
    private PaymentStatusBreakdown paymentStatusBreakdown;
    private BigDecimal totalOutstandingAmount;
    private Integer averageDaysSinceDue;
    private AgingAnalysis agingAnalysis;
    private DaysRange daysRange;

    @Getter
    @Setter
    public static class PaymentStatusBreakdown {
        private StatusCount notPaid;
        private StatusCount partlyPaid;
    }

    @Getter
    @Setter
    public static class StatusCount {
        private Integer count;
    }

    @Getter
    @Setter
    public static class AgingAnalysis {
        private AgingBucket within30Days;
        private AgingBucket within31To90Days;
        private AgingBucket within91To180Days;
        private AgingBucket over180Days;
    }

    @Getter
    @Setter
    public static class AgingBucket {
        private Integer count;
        private BigDecimal amount;
    }

    @Getter
    @Setter
    public static class DaysRange {
        private Integer minDaysOverdue;
        private Integer maxDaysOverdue;
    }
}
