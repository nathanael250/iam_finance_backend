package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LoanDuesSummaryResponse {

    private Integer totalLoans;
    private Integer totalSchedules;
    private BigDecimal totalOutstanding;
    private OverdueInfo overdue;
    private DueTodayInfo dueToday;
    private DueSoonInfo dueSoon;

    @Getter
    @Setter
    public static class OverdueInfo {
        private Integer loans;
        private Integer schedules;
        private BigDecimal amount;
    }

    @Getter
    @Setter
    public static class DueTodayInfo {
        private Integer loans;
        private Integer schedules;
        private BigDecimal amount;
    }

    @Getter
    @Setter
    public static class DueSoonInfo {
        private Integer loans;
        private Integer schedules;
        private BigDecimal amount;
    }
}
