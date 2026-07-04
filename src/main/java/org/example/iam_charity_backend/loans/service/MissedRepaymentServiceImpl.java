package org.example.iam_charity_backend.loans.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class MissedRepaymentServiceImpl implements MissedRepaymentService {

    private final EntityManager entityManager;

    public MissedRepaymentServiceImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MissedRepaymentResponse> getMissedRepayments(
            Integer daysThreshold, String clientSearch, Long loanOfficerId, String branch,
            String sortBy, String sortOrder, int page, int size
    ) {
        if (daysThreshold == null || daysThreshold <= 0) daysThreshold = 336;
        if (sortBy == null || sortBy.isBlank()) sortBy = "days_since_last_unpaid";
        if (sortOrder == null || sortOrder.isBlank()) sortOrder = "DESC";

        StringBuilder whereClause = new StringBuilder();
        whereClause.append(" WHERE DATEDIFF(CURDATE(), ls.due_date) <= :daysThreshold ");
        whereClause.append(" AND ls.total_paid < ls.total_due ");
        whereClause.append(" AND l.status IN ('active', 'disbursed') ");

        List<Object> params = new ArrayList<>();
        params.add(daysThreshold);

        if (clientSearch != null && !clientSearch.isBlank()) {
            whereClause.append(" AND (CONCAT(c.first_name, ' ', c.last_name) LIKE :search OR l.loan_number LIKE :search) ");
            params.add("%" + clientSearch + "%");
        }
        if (loanOfficerId != null) {
            whereClause.append(" AND l.loan_officer_id = :loanOfficerId ");
            params.add(loanOfficerId);
        }
        if (branch != null && !branch.isBlank()) {
            whereClause.append(" AND l.branch = :branch ");
            params.add(branch);
        }

        String mainQuery = """
                SELECT
                    ls.id as schedule_id,
                    ls.loan_id,
                    ls.installment_number,
                    ls.due_date,
                    ls.principal_due,
                    ls.interest_due,
                    ls.total_due,
                    ls.principal_paid,
                    ls.interest_paid,
                    ls.total_paid,
                    (ls.total_due - COALESCE(ls.total_paid, 0)) as outstanding_amount,
                    DATEDIFF(CURDATE(), ls.due_date) as days_since_last_unpaid,
                    ls.status as schedule_status,
                    l.loan_number,
                    l.loan_account,
                    l.status as loan_status,
                    CONCAT(c.first_name, ' ', c.last_name) as client_name,
                    c.client_number,
                    c.mobile as client_mobile,
                    c.email as client_email,
                    CONCAT(u.first_name, ' ', u.last_name) as loan_officer_name,
                    u.employee_id as loan_officer_employee_id,
                    (SELECT MAX(r.payment_date) FROM loan_repayments r WHERE r.loan_id = l.id) as last_payment_date,
                    CASE
                        WHEN ls.total_paid = 0 THEN 'Not Paid'
                        WHEN ls.total_paid < ls.total_due THEN 'Partly Paid'
                        ELSE 'Paid'
                    END as payment_type
                FROM loan_repayment_schedules ls
                JOIN loans l ON ls.loan_id = l.id
                JOIN borrowers c ON l.borrower_id = c.id
                LEFT JOIN users u ON l.loan_officer_id = u.id
                """ + whereClause + """
                ORDER BY """ + sanitizeSortBy(sortBy) + " " + sanitizeSortOrder(sortOrder) + """
                LIMIT :limit OFFSET :offset
                """;

        String countQuery = """
                SELECT COUNT(*)
                FROM loan_repayment_schedules ls
                JOIN loans l ON ls.loan_id = l.id
                JOIN borrowers c ON l.borrower_id = c.id
                LEFT JOIN users u ON l.loan_officer_id = u.id
                """ + whereClause;

        Query countQ = entityManager.createNativeQuery(countQuery);
        for (int i = 0; i < params.size(); i++) {
            countQ.setParameter(i + 1, params.get(i));
        }
        long total = ((Number) countQ.getSingleResult()).longValue();

        Query mainQ = entityManager.createNativeQuery(mainQuery);
        for (int i = 0; i < params.size(); i++) {
            mainQ.setParameter(i + 1, params.get(i));
        }
        mainQ.setParameter("limit", size);
        mainQ.setParameter("offset", page * size);

        List<Object[]> rows = mainQ.getResultList();
        List<MissedRepaymentResponse> content = rows.stream().map(this::mapMissedRepaymentRow).toList();

        Pageable pageable = PageRequest.of(page, size);
        Page<MissedRepaymentResponse> paged = new PageImpl<>(content, pageable, total);
        return PageResponse.from(paged, content);
    }

    @Override
    @Transactional(readOnly = true)
    public MissedRepaymentSummaryResponse getMissedRepaymentsSummary(
            Integer daysThreshold, String branch, Long loanOfficerId
    ) {
        if (daysThreshold == null || daysThreshold <= 0) daysThreshold = 336;

        StringBuilder whereClause = new StringBuilder();
        whereClause.append(" WHERE COALESCE(ls.total_paid, 0) < COALESCE(ls.total_due, 0) ");
        whereClause.append(" AND DATEDIFF(CURDATE(), ls.due_date) <= :daysThreshold ");

        List<Object> params = new ArrayList<>();
        params.add(daysThreshold);

        if (branch != null && !branch.isBlank()) {
            whereClause.append(" AND l.branch = :branch ");
            params.add(branch);
        }
        if (loanOfficerId != null) {
            whereClause.append(" AND l.loan_officer_id = :loanOfficerId ");
            params.add(loanOfficerId);
        }

        String summaryQuery = """
                SELECT
                    COUNT(*) as total_installments,
                    SUM(CASE WHEN COALESCE(ls.total_paid, 0) = 0 THEN 1 ELSE 0 END) as not_paid_count,
                    SUM(CASE WHEN COALESCE(ls.total_paid, 0) > 0 AND COALESCE(ls.total_paid, 0) < COALESCE(ls.total_due, 0) THEN 1 ELSE 0 END) as partly_paid_count,
                    SUM(COALESCE(ls.total_due, 0) - COALESCE(ls.total_paid, 0)) as total_outstanding,
                    AVG(DATEDIFF(CURDATE(), ls.due_date)) as avg_days,
                    SUM(CASE WHEN DATEDIFF(CURDATE(), ls.due_date) <= 30 THEN 1 ELSE 0 END) as within_30,
                    SUM(CASE WHEN DATEDIFF(CURDATE(), ls.due_date) <= 30 THEN (COALESCE(ls.total_due, 0) - COALESCE(ls.total_paid, 0)) ELSE 0 END) as amount_within_30,
                    SUM(CASE WHEN DATEDIFF(CURDATE(), ls.due_date) BETWEEN 31 AND 90 THEN 1 ELSE 0 END) as within_31_90,
                    SUM(CASE WHEN DATEDIFF(CURDATE(), ls.due_date) BETWEEN 31 AND 90 THEN (COALESCE(ls.total_due, 0) - COALESCE(ls.total_paid, 0)) ELSE 0 END) as amount_within_31_90,
                    SUM(CASE WHEN DATEDIFF(CURDATE(), ls.due_date) BETWEEN 91 AND 180 THEN 1 ELSE 0 END) as within_91_180,
                    SUM(CASE WHEN DATEDIFF(CURDATE(), ls.due_date) BETWEEN 91 AND 180 THEN (COALESCE(ls.total_due, 0) - COALESCE(ls.total_paid, 0)) ELSE 0 END) as amount_within_91_180,
                    SUM(CASE WHEN DATEDIFF(CURDATE(), ls.due_date) > 180 THEN 1 ELSE 0 END) as over_180,
                    SUM(CASE WHEN DATEDIFF(CURDATE(), ls.due_date) > 180 THEN (COALESCE(ls.total_due, 0) - COALESCE(ls.total_paid, 0)) ELSE 0 END) as amount_over_180,
                    MIN(DATEDIFF(CURDATE(), ls.due_date)) as min_days,
                    MAX(DATEDIFF(CURDATE(), ls.due_date)) as max_days
                FROM loan_repayment_schedules ls
                LEFT JOIN loans l ON ls.loan_id = l.id
                """ + whereClause;

        Query q = entityManager.createNativeQuery(summaryQuery);
        for (int i = 0; i < params.size(); i++) {
            q.setParameter(i + 1, params.get(i));
        }

        Object[] row = (Object[]) q.getSingleResult();
        return mapSummaryRow(row, daysThreshold);
    }

    private MissedRepaymentResponse mapMissedRepaymentRow(Object[] row) {
        MissedRepaymentResponse r = new MissedRepaymentResponse();
        r.setScheduleId(toLong(row[0]));
        r.setLoanId(toLong(row[1]));
        r.setInstallmentNumber(toInteger(row[2]));
        r.setDueDate(toLocalDate(row[3]));
        r.setPrincipalPaid(toBigDecimal(row[5]));
        r.setInterestPaid(toBigDecimal(row[6]));
        r.setTotalPaid(toBigDecimal(row[7]));
        r.setOutstandingAmount(toBigDecimal(row[8]));
        r.setDaysSinceLastUnpaid(toInteger(row[9]));
        r.setScheduleStatus(toString(row[10]));
        r.setLoanNumber(toString(row[11]));
        r.setLoanAccount(toString(row[12]));
        r.setLoanStatus(toString(row[13]));
        r.setClientName(toString(row[15]));
        r.setClientNumber(toString(row[16]));
        r.setClientMobile(toString(row[17]));
        r.setClientEmail(toString(row[18]));
        r.setLoanOfficerName(toString(row[19]));
        r.setLoanOfficerEmployeeId(toString(row[20]));
        r.setLastPaymentDate(toLocalDate(row[21]));
        r.setPaymentType(toString(row[22]));
        r.setPrincipalDue(toBigDecimal(row[4]));
        r.setInterestDue(toBigDecimal(row[4]));
        r.setTotalDue(toBigDecimal(row[4]));
        return r;
    }

    private MissedRepaymentSummaryResponse mapSummaryRow(Object[] row, int daysThreshold) {
        MissedRepaymentSummaryResponse s = new MissedRepaymentSummaryResponse();
        s.setDaysThreshold(daysThreshold);
        s.setTotalInstallmentsWithinThreshold(toInteger(row[0]));
        s.setTotalOutstandingAmount(toBigDecimal(row[3]));
        s.setAverageDaysSinceDue(toInteger(row[4]));

        MissedRepaymentSummaryResponse.PaymentStatusBreakdown psb = new MissedRepaymentSummaryResponse.PaymentStatusBreakdown();
        MissedRepaymentSummaryResponse.StatusCount notPaid = new MissedRepaymentSummaryResponse.StatusCount();
        notPaid.setCount(toInteger(row[1]));
        psb.setNotPaid(notPaid);
        MissedRepaymentSummaryResponse.StatusCount partlyPaid = new MissedRepaymentSummaryResponse.StatusCount();
        partlyPaid.setCount(toInteger(row[2]));
        psb.setPartlyPaid(partlyPaid);
        s.setPaymentStatusBreakdown(psb);

        MissedRepaymentSummaryResponse.AgingAnalysis aa = new MissedRepaymentSummaryResponse.AgingAnalysis();
        MissedRepaymentSummaryResponse.AgingBucket b30 = new MissedRepaymentSummaryResponse.AgingBucket();
        b30.setCount(toInteger(row[5]));
        b30.setAmount(toBigDecimal(row[6]));
        aa.setWithin30Days(b30);
        MissedRepaymentSummaryResponse.AgingBucket b3190 = new MissedRepaymentSummaryResponse.AgingBucket();
        b3190.setCount(toInteger(row[7]));
        b3190.setAmount(toBigDecimal(row[8]));
        aa.setWithin31To90Days(b3190);
        MissedRepaymentSummaryResponse.AgingBucket b91180 = new MissedRepaymentSummaryResponse.AgingBucket();
        b91180.setCount(toInteger(row[9]));
        b91180.setAmount(toBigDecimal(row[10]));
        aa.setWithin91To180Days(b91180);
        MissedRepaymentSummaryResponse.AgingBucket b180 = new MissedRepaymentSummaryResponse.AgingBucket();
        b180.setCount(toInteger(row[11]));
        b180.setAmount(toBigDecimal(row[12]));
        aa.setOver180Days(b180);
        s.setAgingAnalysis(aa);

        MissedRepaymentSummaryResponse.DaysRange dr = new MissedRepaymentSummaryResponse.DaysRange();
        dr.setMinDaysOverdue(toInteger(row[13]));
        dr.setMaxDaysOverdue(toInteger(row[14]));
        s.setDaysRange(dr);

        return s;
    }

    private String sanitizeSortBy(String sortBy) {
        return switch (sortBy) {
            case "client_name", "days_since_last_unpaid", "outstanding_amount", "due_date", "loan_number" -> sortBy;
            default -> "days_since_last_unpaid";
        };
    }

    private String sanitizeSortOrder(String sortOrder) {
        return "ASC".equalsIgnoreCase(sortOrder) ? "ASC" : "DESC";
    }

    private Long toLong(Object o) { return o == null ? null : ((Number) o).longValue(); }
    private Integer toInteger(Object o) { return o == null ? null : ((Number) o).intValue(); }
    private BigDecimal toBigDecimal(Object o) { return o == null ? BigDecimal.ZERO : new BigDecimal(o.toString()); }
    private String toString(Object o) { return o == null ? null : o.toString(); }
    private java.time.LocalDate toLocalDate(Object o) {
        if (o == null) return null;
        if (o instanceof java.sql.Date d) return d.toLocalDate();
        if (o instanceof java.time.LocalDate ld) return ld;
        return java.time.LocalDate.parse(o.toString());
    }
}
