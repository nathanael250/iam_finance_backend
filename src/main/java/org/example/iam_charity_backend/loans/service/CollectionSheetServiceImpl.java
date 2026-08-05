package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.loans.dto.response.CollectionSheetResponse;
import org.example.iam_charity_backend.loans.dto.response.DailyCollectionSheetRowResponse;
import org.example.iam_charity_backend.loans.dto.response.DailyCollectionSheetTotalsResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSheetRowResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSheetTotalsResponse;
import org.example.iam_charity_backend.loans.dto.response.PastMaturityLoanRowResponse;
import org.example.iam_charity_backend.loans.dto.response.PastMaturityLoanTotalsResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CollectionSheetServiceImpl implements CollectionSheetService {

    private static final List<LoanStatus> COLLECTIBLE_LOAN_STATUSES = List.of(
            LoanStatus.ACTIVE,
            LoanStatus.DISBURSED
    );

    private final LoanRepaymentScheduleRepository scheduleRepository;
    private final LoanRepository loanRepository;

    public CollectionSheetServiceImpl(
            LoanRepaymentScheduleRepository scheduleRepository,
            LoanRepository loanRepository
    ) {
        this.scheduleRepository = scheduleRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CollectionSheetResponse<DailyCollectionSheetRowResponse, DailyCollectionSheetTotalsResponse> getDailyCollectionSheet(
            Long branchId,
            Long loanProductId,
            Long loanOfficerId,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        validateBranch(branchId);
        if (fromDate == null) throw new BadRequestException("From date is required");
        if (toDate == null) throw new BadRequestException("To date is required");
        if (toDate.isBefore(fromDate)) throw new BadRequestException("To date cannot be before from date");

        List<LoanRepaymentSchedule> schedules = scheduleRepository.findDailyCollectionSchedules(
                branchId, loanProductId, loanOfficerId, fromDate, toDate, COLLECTIBLE_LOAN_STATUSES
        );
        List<DailyCollectionSheetRowResponse> rows = schedules.stream()
                .map(this::toDailyRow)
                .toList();

        DailyCollectionSheetTotalsResponse totals = new DailyCollectionSheetTotalsResponse();
        totals.setTotalLoans(countDistinctLoans(schedules));
        totals.setTotalInstallments(rows.size());
        for (DailyCollectionSheetRowResponse row : rows) {
            totals.setTotalPrincipalDue(totals.getTotalPrincipalDue().add(row.getPrincipalDue()));
            totals.setTotalInterestDue(totals.getTotalInterestDue().add(row.getInterestDue()));
            totals.setTotalPenalties(totals.getTotalPenalties().add(row.getPenaltyDue()));
            totals.setTotalAmountDue(totals.getTotalAmountDue().add(row.getTotalDue()));
        }

        return new CollectionSheetResponse<>(rows, totals);
    }

    @Override
    @Transactional(readOnly = true)
    public CollectionSheetResponse<MissedRepaymentSheetRowResponse, MissedRepaymentSheetTotalsResponse> getMissedRepaymentSheet(
            Long branchId,
            Long loanProductId,
            Long loanOfficerId,
            LocalDate missedUntilDate
    ) {
        validateBranch(branchId);
        if (missedUntilDate == null) throw new BadRequestException("Missed until date is required");

        List<LoanRepaymentSchedule> schedules = scheduleRepository.findMissedRepaymentSchedules(
                branchId, loanProductId, loanOfficerId, missedUntilDate, COLLECTIBLE_LOAN_STATUSES
        );
        List<MissedRepaymentSheetRowResponse> rows = schedules.stream()
                .map(this::toMissedRow)
                .toList();

        MissedRepaymentSheetTotalsResponse totals = new MissedRepaymentSheetTotalsResponse();
        totals.setTotalOverdueLoans(countDistinctLoans(schedules));
        totals.setTotalOverdueInstallments(rows.size());
        for (MissedRepaymentSheetRowResponse row : rows) {
            totals.setTotalPrincipal(totals.getTotalPrincipal().add(row.getPrincipalDue()));
            totals.setTotalInterest(totals.getTotalInterest().add(row.getInterestDue()));
            totals.setTotalPenalty(totals.getTotalPenalty().add(row.getPenaltyDue()));
            totals.setGrandTotal(totals.getGrandTotal().add(row.getTotalDue()));
        }

        return new CollectionSheetResponse<>(rows, totals);
    }

    @Override
    @Transactional(readOnly = true)
    public CollectionSheetResponse<PastMaturityLoanRowResponse, PastMaturityLoanTotalsResponse> getPastMaturityLoans(
            Long branchId,
            Long loanProductId,
            Long loanOfficerId,
            LocalDate maturityDate
    ) {
        validateBranch(branchId);
        if (maturityDate == null) throw new BadRequestException("Maturity date is required");

        List<Loan> loans = loanRepository.findPastMaturityCollectionLoans(
                branchId, loanProductId, loanOfficerId, maturityDate, LoanStatus.ACTIVE
        );
        if (loans.isEmpty()) {
            return new CollectionSheetResponse<>(List.of(), new PastMaturityLoanTotalsResponse());
        }

        List<Long> loanIds = loans.stream().map(Loan::getId).toList();
        Map<Long, List<LoanRepaymentSchedule>> schedulesByLoanId = scheduleRepository.findUnpaidSchedulesByLoanIds(loanIds)
                .stream()
                .collect(Collectors.groupingBy(schedule -> schedule.getLoan().getId()));

        List<PastMaturityLoanRowResponse> rows = loans.stream()
                .map(loan -> toPastMaturityRow(loan, schedulesByLoanId.getOrDefault(loan.getId(), List.of())))
                .toList();

        PastMaturityLoanTotalsResponse totals = new PastMaturityLoanTotalsResponse();
        totals.setTotalLoans(rows.size());
        for (PastMaturityLoanRowResponse row : rows) {
            totals.setTotalOutstandingPrincipal(totals.getTotalOutstandingPrincipal().add(row.getOutstandingPrincipal()));
            totals.setTotalOutstandingInterest(totals.getTotalOutstandingInterest().add(row.getOutstandingInterest()));
            totals.setTotalOutstandingPenalty(totals.getTotalOutstandingPenalty().add(row.getOutstandingPenalty()));
            totals.setGrandTotalOutstanding(totals.getGrandTotalOutstanding().add(row.getTotalOutstanding()));
        }

        return new CollectionSheetResponse<>(rows, totals);
    }

    private DailyCollectionSheetRowResponse toDailyRow(LoanRepaymentSchedule schedule) {
        Loan loan = schedule.getLoan();
        DailyCollectionSheetRowResponse row = new DailyCollectionSheetRowResponse();
        row.setBorrowerId(loan.getBorrower().getId());
        row.setBorrowerName(borrowerName(loan));
        row.setLoanId(loan.getId());
        row.setLoanNumber(loan.getLoanNumber());
        row.setScheduleId(schedule.getId());
        row.setDueDate(schedule.getDueDate());
        row.setInstallmentNumber(schedule.getInstallmentNumber());
        row.setPrincipalDue(remaining(schedule.getPrincipalDue(), schedule.getPrincipalPaid()));
        row.setInterestDue(remaining(schedule.getInterestDue(), schedule.getInterestPaid()));
        row.setFeesDue(remaining(schedule.getFeesDue(), schedule.getFeesPaid()));
        row.setPenaltyDue(remaining(schedule.getPenaltyAmount(), schedule.getPenaltyPaid()));
        row.setTotalDue(row.getPrincipalDue()
                .add(row.getInterestDue())
                .add(row.getFeesDue())
                .add(row.getPenaltyDue()));
        row.setPhone(loan.getBorrower().getMobile());
        row.setLoanOfficer(loanOfficerName(loan));
        row.setBranch(loan.getBranch().getName());
        return row;
    }

    private MissedRepaymentSheetRowResponse toMissedRow(LoanRepaymentSchedule schedule) {
        Loan loan = schedule.getLoan();
        MissedRepaymentSheetRowResponse row = new MissedRepaymentSheetRowResponse();
        row.setBorrowerName(borrowerName(loan));
        row.setLoanNumber(loan.getLoanNumber());
        row.setInstallmentNumber(schedule.getInstallmentNumber());
        row.setDueDate(schedule.getDueDate());
        row.setDaysLate(Math.max(0, ChronoUnit.DAYS.between(schedule.getDueDate(), LocalDate.now())));
        row.setPrincipalDue(remaining(schedule.getPrincipalDue(), schedule.getPrincipalPaid()));
        row.setInterestDue(remaining(schedule.getInterestDue(), schedule.getInterestPaid()));
        row.setPenaltyDue(remaining(schedule.getPenaltyAmount(), schedule.getPenaltyPaid()));
        row.setTotalDue(row.getPrincipalDue()
                .add(row.getInterestDue())
                .add(row.getPenaltyDue()));
        row.setPhone(loan.getBorrower().getMobile());
        return row;
    }

    private PastMaturityLoanRowResponse toPastMaturityRow(Loan loan, List<LoanRepaymentSchedule> schedules) {
        PastMaturityLoanRowResponse row = new PastMaturityLoanRowResponse();
        row.setBorrowerName(borrowerName(loan));
        row.setLoanNumber(loan.getLoanNumber());
        row.setReleasedDate(loan.getDisbursementDate() == null ? null : loan.getDisbursementDate().toLocalDate());
        row.setMaturityDate(loan.getMaturityDate());
        row.setOutstandingPrincipal(sumRemainingPrincipal(schedules));
        row.setOutstandingInterest(sumRemainingInterest(schedules));
        row.setOutstandingPenalty(sumRemainingPenalty(schedules));
        row.setTotalOutstanding(row.getOutstandingPrincipal()
                .add(row.getOutstandingInterest())
                .add(row.getOutstandingPenalty()));
        row.setPhone(loan.getBorrower().getMobile());
        row.setLoanOfficer(loanOfficerName(loan));
        return row;
    }

    private long countDistinctLoans(List<LoanRepaymentSchedule> schedules) {
        Set<Long> loanIds = new HashSet<>();
        for (LoanRepaymentSchedule schedule : schedules) {
            loanIds.add(schedule.getLoan().getId());
        }
        return loanIds.size();
    }

    private BigDecimal sumRemainingPrincipal(List<LoanRepaymentSchedule> schedules) {
        return schedules.stream()
                .map(schedule -> remaining(schedule.getPrincipalDue(), schedule.getPrincipalPaid()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumRemainingInterest(List<LoanRepaymentSchedule> schedules) {
        return schedules.stream()
                .map(schedule -> remaining(schedule.getInterestDue(), schedule.getInterestPaid()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumRemainingPenalty(List<LoanRepaymentSchedule> schedules) {
        return schedules.stream()
                .map(schedule -> remaining(schedule.getPenaltyAmount(), schedule.getPenaltyPaid()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal remaining(BigDecimal due, BigDecimal paid) {
        BigDecimal amountDue = due == null ? BigDecimal.ZERO : due;
        BigDecimal amountPaid = paid == null ? BigDecimal.ZERO : paid;
        return amountDue.subtract(amountPaid).max(BigDecimal.ZERO);
    }

    private String borrowerName(Loan loan) {
        return joinNames(
                loan.getBorrower().getFirstName(),
                loan.getBorrower().getMiddleName(),
                loan.getBorrower().getLastName()
        );
    }

    private String loanOfficerName(Loan loan) {
        return loan.getLoanOfficer() == null ? null : loan.getLoanOfficer().getName();
    }

    private String joinNames(String... names) {
        StringBuilder builder = new StringBuilder();
        for (String name : names) {
            if (name == null || name.isBlank()) continue;
            if (!builder.isEmpty()) builder.append(' ');
            builder.append(name.trim());
        }
        return builder.toString();
    }

    private void validateBranch(Long branchId) {
        if (branchId == null) {
            throw new BadRequestException("Branch is required");
        }
    }
}
