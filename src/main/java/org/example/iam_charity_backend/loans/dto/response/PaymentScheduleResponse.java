package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class PaymentScheduleResponse {

    private List<PaymentScheduleRow> paymentSchedule;
    private ScheduleSummary scheduleSummary;

    @Getter
    @Setter
    public static class PaymentScheduleRow {
        private Integer installmentNumber;
        private String dueDate;
        private BigDecimal principalAmount;
        private BigDecimal interestAmount;
        private BigDecimal installmentAmount;
        private BigDecimal balanceAfter;
    }

    @Getter
    @Setter
    public static class ScheduleSummary {
        private Integer totalPayments;
        private BigDecimal totalAmount;
        private BigDecimal totalPrincipal;
        private BigDecimal totalInterest;
        private String firstPaymentDate;
        private String lastPaymentDate;
    }
}
