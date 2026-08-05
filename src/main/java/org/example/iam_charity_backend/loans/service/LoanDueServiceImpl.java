package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanDueResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanDuesSummaryResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule.ScheduleStatus;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LoanDueServiceImpl implements LoanDueService {

    private static final List<ScheduleStatus> DUE_STATUSES = List.of(
            ScheduleStatus.PENDING,
            ScheduleStatus.PARTIAL,
            ScheduleStatus.OVERDUE
    );

    private static final List<LoanStatus> ACTIVE_LOAN_STATUSES = List.of(
            LoanStatus.DISBURSED,
            LoanStatus.ACTIVE
    );

    private final LoanRepository loanRepository;
    private final LoanRepaymentScheduleRepository loanRepaymentScheduleRepository;

    public LoanDueServiceImpl(
            LoanRepository loanRepository,
            LoanRepaymentScheduleRepository loanRepaymentScheduleRepository
    ) {
        this.loanRepository = loanRepository;
        this.loanRepaymentScheduleRepository = loanRepaymentScheduleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanDueResponse> getOverdueLoans(int page, int size) {
        List<Long> loanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBefore(
                DUE_STATUSES, LocalDate.now()
        );
        return buildPageResponse(loanIds, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanDueResponse> getUpcomingDueLoans(int days, int page, int size) {
        if (days <= 0) throw new BadRequestException("Days must be greater than 0");
        LocalDate fromDate = LocalDate.now();
        LocalDate toDate = fromDate.plusDays(days);
        List<Long> loanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBetween(
                DUE_STATUSES, fromDate, toDate
        );
        return buildPageResponse(loanIds, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanDueResponse> getNoRepaymentLoans(int page, int size) {
        List<Long> loanIds = loanRepository.findLoanIdsWithNoRepayments(ACTIVE_LOAN_STATUSES);
        return buildPageResponse(loanIds, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanDueResponse> getPastMaturityDateLoans(int page, int size) {
        List<Long> loanIds = loanRepository.findLoanIdsPastMaturityDate(ACTIVE_LOAN_STATUSES, LocalDate.now());
        return buildPageResponse(loanIds, page, size, true);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanDueResponse> getPrincipalOutstandingLoans(int page, int size) {
        List<Long> loanIds = loanRepository.findLoanIdsWithPrincipalOutstanding(ACTIVE_LOAN_STATUSES);
        return buildPageResponse(loanIds, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanDueResponse> getLoansLateByMonths(int months, int page, int size) {
        if (months <= 0) throw new BadRequestException("Months must be greater than 0");
        LocalDate cutoffDate = LocalDate.now().minusMonths(months);
        List<Long> loanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBefore(
                DUE_STATUSES, cutoffDate
        );
        return buildPageResponse(loanIds, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDueResponse> getOverdueLoansSummary() {
        List<Long> loanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBefore(
                DUE_STATUSES, LocalDate.now()
        );
        return buildDueResponses(loanIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDueResponse> getUpcomingDueLoansSummary(int days) {
        if (days <= 0) throw new BadRequestException("Days must be greater than 0");
        LocalDate fromDate = LocalDate.now();
        LocalDate toDate = fromDate.plusDays(days);
        List<Long> loanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBetween(
                DUE_STATUSES, fromDate, toDate
        );
        return buildDueResponses(loanIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDueResponse> getNoRepaymentLoansSummary() {
        List<Long> loanIds = loanRepository.findLoanIdsWithNoRepayments(ACTIVE_LOAN_STATUSES);
        return buildDueResponses(loanIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDueResponse> getPastMaturityDateLoansSummary() {
        List<Long> loanIds = loanRepository.findLoanIdsPastMaturityDate(ACTIVE_LOAN_STATUSES, LocalDate.now());
        return buildDueResponses(loanIds, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDueResponse> getPrincipalOutstandingLoansSummary() {
        List<Long> loanIds = loanRepository.findLoanIdsWithPrincipalOutstanding(ACTIVE_LOAN_STATUSES);
        return buildDueResponses(loanIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDueResponse> getLoansLateByMonthsSummary(int months) {
        if (months <= 0) throw new BadRequestException("Months must be greater than 0");
        LocalDate cutoffDate = LocalDate.now().minusMonths(months);
        List<Long> loanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBefore(
                DUE_STATUSES, cutoffDate
        );
        return buildDueResponses(loanIds);
    }

    private PageResponse<LoanDueResponse> buildPageResponse(List<Long> loanIds, int page, int size) {
        return buildPageResponse(loanIds, page, size, false);
    }

    private PageResponse<LoanDueResponse> buildPageResponse(List<Long> loanIds, int page, int size, boolean pastMaturity) {
        if (loanIds.isEmpty()) {
            return PageResponse.from(Page.empty(PageRequest.of(page, size)), List.of());
        }
        Pageable pageable = PaginationUtils.createPageRequest(page, size);
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), loanIds.size());
        List<Long> pagedIds = loanIds.subList(start, end);
        Page<Long> pagedLoanIds = new PageImpl<>(pagedIds, pageable, loanIds.size());
        List<LoanDueResponse> content = buildDueResponses(pagedIds, pastMaturity);
        return PageResponse.from(pagedLoanIds, content);
    }

    private List<LoanDueResponse> buildDueResponses(List<Long> loanIds) {
        return buildDueResponses(loanIds, false);
    }

    private List<LoanDueResponse> buildDueResponses(List<Long> loanIds, boolean pastMaturity) {
        List<Loan> loans = loanRepository.findAllById(loanIds);
        Map<Long, List<LoanRepaymentSchedule>> schedulesByLoanId = loanRepaymentScheduleRepository
                .findAllById(
                        loans.stream()
                                .flatMap(loan -> loanRepaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loan.getId()).stream())
                                .map(LoanRepaymentSchedule::getId)
                                .toList()
                )
                .stream()
                .collect(Collectors.groupingBy(s -> s.getLoan().getId()));

        List<LoanDueResponse> responses = new ArrayList<>();
        for (Loan loan : loans) {
            List<LoanRepaymentSchedule> schedules = schedulesByLoanId.getOrDefault(loan.getId(), List.of());
            responses.add(buildDueResponse(loan, schedules, pastMaturity));
        }
        return responses;
    }

    private LoanDueResponse buildDueResponse(Loan loan, List<LoanRepaymentSchedule> schedules, boolean pastMaturity) {
        LoanDueResponse response = new LoanDueResponse();
        response.setLoanId(loan.getId());
        response.setLoanNumber(loan.getLoanNumber());
        response.setLoanAccount(loan.getLoanAccount());
        response.setBorrowerId(loan.getBorrower().getId());
        response.setBorrowerName(loan.getBorrower().getFirstName() + " " + loan.getBorrower().getLastName());
        response.setBorrowerMobile(loan.getBorrower().getMobile());
        response.setBranchId(loan.getBranch().getId());
        response.setBranchName(loan.getBranch().getName());
        if (loan.getLoanOfficer() != null) {
            response.setLoanOfficerId(loan.getLoanOfficer().getId());
            response.setLoanOfficerName(loan.getLoanOfficer().getName());
        }
        response.setDisbursedAmount(loan.getDisbursedAmount());
        response.setApprovedAmount(loan.getApprovedAmount());
        response.setCurrency(loan.getCurrency());
        response.setMaturityDate(loan.getMaturityDate());

        LocalDate today = LocalDate.now();
        int overdueCount = 0;
        BigDecimal overdueAmount = BigDecimal.ZERO;
        Integer maxDaysOverdue = 0;
        LoanRepaymentSchedule nextDue = null;

        for (LoanRepaymentSchedule schedule : schedules) {
            if (schedule.getStatus() == ScheduleStatus.PAID) continue;
            BigDecimal remaining = defaultZero(schedule.getTotalDue()).subtract(defaultZero(schedule.getTotalPaid()));
            boolean scheduleIsPastMaturity = pastMaturity
                    && loan.getMaturityDate() != null
                    && loan.getMaturityDate().isBefore(today);

            if (schedule.getDueDate().isBefore(today) || scheduleIsPastMaturity) {
                overdueCount++;
                overdueAmount = overdueAmount.add(remaining);
                LocalDate overdueFromDate = scheduleIsPastMaturity && loan.getMaturityDate().isBefore(schedule.getDueDate())
                        ? loan.getMaturityDate()
                        : schedule.getDueDate();
                int computedDaysOverdue = (int) ChronoUnit.DAYS.between(overdueFromDate, today);
                if (computedDaysOverdue > maxDaysOverdue) maxDaysOverdue = computedDaysOverdue;
            } else if (nextDue == null || schedule.getDueDate().isBefore(nextDue.getDueDate())) {
                nextDue = schedule;
            }
        }

        response.setOverdueInstallmentCount(overdueCount);
        response.setOverdueAmount(overdueAmount);
        response.setDaysOverdue(maxDaysOverdue);

        if (!pastMaturity && nextDue != null) {
            response.setNextDueInstallmentNumber(nextDue.getInstallmentNumber());
            response.setNextDueDate(nextDue.getDueDate());
            response.setNextDueAmount(defaultZero(nextDue.getTotalDue()).subtract(defaultZero(nextDue.getTotalPaid())));
        }

        return response;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    @Override
    @Transactional(readOnly = true)
    public LoanDuesSummaryResponse getDuesSummary() {
        List<Long> overdueLoanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBefore(
                DUE_STATUSES, LocalDate.now()
        );
        List<Long> upcomingLoanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBetween(
                DUE_STATUSES, LocalDate.now(), LocalDate.now().plusDays(30)
        );
        List<Long> noRepaymentLoanIds = loanRepository.findLoanIdsWithNoRepayments(ACTIVE_LOAN_STATUSES);

        List<Loan> overdueLoans = loanRepository.findAllById(overdueLoanIds);
        List<Loan> upcomingLoans = loanRepository.findAllById(upcomingLoanIds);
        List<Loan> noRepaymentLoans = loanRepository.findAllById(noRepaymentLoanIds);

        BigDecimal overdueAmount = BigDecimal.ZERO;
        int overdueSchedules = 0;
        for (Loan loan : overdueLoans) {
            List<LoanRepaymentSchedule> schedules = loanRepaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loan.getId());
            for (LoanRepaymentSchedule s : schedules) {
                if (s.getStatus() != ScheduleStatus.PAID && s.getDueDate().isBefore(LocalDate.now())) {
                    overdueAmount = overdueAmount.add(s.getTotalDue().subtract(s.getTotalPaid()));
                    overdueSchedules++;
                }
            }
        }

        BigDecimal upcomingAmount = BigDecimal.ZERO;
        int upcomingSchedules = 0;
        for (Loan loan : upcomingLoans) {
            List<LoanRepaymentSchedule> schedules = loanRepaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loan.getId());
            LocalDate today = LocalDate.now();
            LocalDate weekFromNow = today.plusDays(7);
            for (LoanRepaymentSchedule s : schedules) {
                if (s.getStatus() != ScheduleStatus.PAID && !s.getDueDate().isBefore(today) && !s.getDueDate().isAfter(weekFromNow)) {
                    upcomingAmount = upcomingAmount.add(s.getTotalDue().subtract(s.getTotalPaid()));
                    upcomingSchedules++;
                }
            }
        }

        LoanDuesSummaryResponse summary = new LoanDuesSummaryResponse();
        summary.setTotalLoans(overdueLoans.size() + upcomingLoans.size() + noRepaymentLoans.size());
        summary.setTotalSchedules(overdueSchedules + upcomingSchedules);
        summary.setTotalOutstanding(overdueAmount.add(upcomingAmount));

        LoanDuesSummaryResponse.OverdueInfo overdueInfo = new LoanDuesSummaryResponse.OverdueInfo();
        overdueInfo.setLoans(overdueLoans.size());
        overdueInfo.setSchedules(overdueSchedules);
        overdueInfo.setAmount(overdueAmount);
        summary.setOverdue(overdueInfo);

        LoanDuesSummaryResponse.DueTodayInfo dueTodayInfo = new LoanDuesSummaryResponse.DueTodayInfo();
        dueTodayInfo.setLoans(0);
        dueTodayInfo.setSchedules(0);
        dueTodayInfo.setAmount(BigDecimal.ZERO);
        summary.setDueToday(dueTodayInfo);

        LoanDuesSummaryResponse.DueSoonInfo dueSoonInfo = new LoanDuesSummaryResponse.DueSoonInfo();
        dueSoonInfo.setLoans(upcomingLoans.size());
        dueSoonInfo.setSchedules(upcomingSchedules);
        dueSoonInfo.setAmount(upcomingAmount);
        summary.setDueSoon(dueSoonInfo);

        return summary;
    }
}
