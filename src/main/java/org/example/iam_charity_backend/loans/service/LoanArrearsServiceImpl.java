package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanArrearsResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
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
public class LoanArrearsServiceImpl implements LoanArrearsService {

    private static final List<ScheduleStatus> DUE_STATUSES = List.of(
            ScheduleStatus.PENDING,
            ScheduleStatus.PARTIAL,
            ScheduleStatus.OVERDUE
    );

    private final LoanRepository loanRepository;
    private final LoanRepaymentScheduleRepository loanRepaymentScheduleRepository;

    public LoanArrearsServiceImpl(
            LoanRepository loanRepository,
            LoanRepaymentScheduleRepository loanRepaymentScheduleRepository
    ) {
        this.loanRepository = loanRepository;
        this.loanRepaymentScheduleRepository = loanRepaymentScheduleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanArrearsResponse> getLoansInArrears(int page, int size) {
        List<Long> loanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBefore(
                DUE_STATUSES, LocalDate.now()
        );
        if (loanIds.isEmpty()) {
            return PageResponse.from(Page.empty(PageRequest.of(page, size)), List.of());
        }

        Pageable pageable = PaginationUtils.createPageRequest(page, size);
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), loanIds.size());
        List<Long> pagedIds = loanIds.subList(start, end);

        Page<Long> pagedLoanIds = new PageImpl<>(pagedIds, pageable, loanIds.size());
        List<LoanArrearsResponse> content = buildArrearsResponses(pagedIds);
        return PageResponse.from(pagedLoanIds, content);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanArrearsResponse> getLoansInArrearsSummary() {
        List<Long> loanIds = loanRepaymentScheduleRepository.findLoanIdsByScheduleStatusesAndDueDateBefore(
                DUE_STATUSES, LocalDate.now()
        );
        return buildArrearsResponses(loanIds);
    }

    private List<LoanArrearsResponse> buildArrearsResponses(List<Long> loanIds) {
        List<Loan> loans = loanRepository.findAllById(loanIds);

        Map<Long, List<LoanRepaymentSchedule>> schedulesByLoanId = loanRepaymentScheduleRepository
                .findAllById(
                        loans.stream()
                                .flatMap(loan -> loanRepaymentScheduleRepository
                                        .findByLoanIdOrderByInstallmentNumberAsc(loan.getId())
                                        .stream())
                                .map(LoanRepaymentSchedule::getId)
                                .toList()
                )
                .stream()
                .collect(Collectors.groupingBy(s -> s.getLoan().getId()));

        List<LoanArrearsResponse> responses = new ArrayList<>();
        for (Loan loan : loans) {
            List<LoanRepaymentSchedule> schedules = schedulesByLoanId
                    .getOrDefault(loan.getId(), List.of());
            responses.add(buildArrearsResponse(loan, schedules));
        }
        return responses;
    }

    private LoanArrearsResponse buildArrearsResponse(Loan loan, List<LoanRepaymentSchedule> schedules) {
        LoanArrearsResponse response = new LoanArrearsResponse();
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
        response.setCurrency(loan.getCurrency());
        response.setMaturityDate(loan.getMaturityDate());

        LocalDate today = LocalDate.now();
        int missedCount = 0;
        LocalDate oldestUnpaidDueDate = null;
        BigDecimal overduePrincipal = BigDecimal.ZERO;
        BigDecimal overdueInterest = BigDecimal.ZERO;
        BigDecimal overdueFees = BigDecimal.ZERO;
        BigDecimal overduePenalties = BigDecimal.ZERO;
        BigDecimal totalArrears = BigDecimal.ZERO;
        BigDecimal totalOutstanding = BigDecimal.ZERO;
        int maxDaysInArrears = 0;

        for (LoanRepaymentSchedule schedule : schedules) {
            BigDecimal remaining = defaultZero(schedule.getTotalDue()).subtract(defaultZero(schedule.getTotalPaid()));
            totalOutstanding = totalOutstanding.add(remaining);

            if (schedule.getDueDate().isBefore(today) && schedule.getStatus() != ScheduleStatus.PAID) {
                missedCount++;
                totalArrears = totalArrears.add(remaining);
                overduePrincipal = overduePrincipal.add(defaultZero(schedule.getPrincipalDue()).subtract(defaultZero(schedule.getPrincipalPaid())));
                overdueInterest = overdueInterest.add(defaultZero(schedule.getInterestDue()).subtract(defaultZero(schedule.getInterestPaid())));
                overdueFees = overdueFees.add(defaultZero(schedule.getFeesDue()).subtract(defaultZero(schedule.getFeesPaid())));
                overduePenalties = overduePenalties.add(defaultZero(schedule.getPenaltyAmount()).subtract(defaultZero(schedule.getPenaltyPaid())));
                if (oldestUnpaidDueDate == null || schedule.getDueDate().isBefore(oldestUnpaidDueDate)) {
                    oldestUnpaidDueDate = schedule.getDueDate();
                }
                int daysInArrears = (int) ChronoUnit.DAYS.between(schedule.getDueDate(), today);
                if (daysInArrears > maxDaysInArrears) {
                    maxDaysInArrears = daysInArrears;
                }
            }
        }

        response.setOldestUnpaidDueDate(oldestUnpaidDueDate);
        response.setMissedInstallments(missedCount);
        response.setOverduePrincipal(overduePrincipal.max(BigDecimal.ZERO));
        response.setOverdueInterest(overdueInterest.max(BigDecimal.ZERO));
        response.setOverdueFees(overdueFees.max(BigDecimal.ZERO));
        response.setOverduePenalties(overduePenalties.max(BigDecimal.ZERO));
        response.setTotalArrearsAmount(totalArrears);
        response.setDaysInArrears(maxDaysInArrears);
        response.setTotalOutstandingBalance(totalOutstanding);

        return response;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
