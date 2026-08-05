package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.accounting.entity.JournalEntry;
import org.example.iam_charity_backend.accounting.service.AccountingPostingService;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanRepaymentRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanRepayment;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule.ScheduleStatus;
import org.example.iam_charity_backend.loans.mapper.LoanRepaymentMapper;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceContext;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceService;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanRepaymentServiceImpl implements LoanRepaymentService {
    private static final String DEFAULT_COMPANY = ChartOfAccount.DEFAULT_COMPANY_NAME;
    private static final String DEFAULT_CASH_ACCOUNT_CODE = "1010";

    private static final List<ScheduleStatus> PENDING_STATUSES = List.of(
            ScheduleStatus.PENDING,
            ScheduleStatus.PARTIAL,
            ScheduleStatus.OVERDUE
    );

    private final LoanRepaymentRepository loanRepaymentRepository;
    private final LoanRepository loanRepository;
    private final LoanRepaymentScheduleRepository loanRepaymentScheduleRepository;
    private final UserRepository userRepository;
    private final LoanRepaymentMapper loanRepaymentMapper;
    private final NumberSequenceService numberSequenceService;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final AccountingPostingService accountingPostingService;

    public LoanRepaymentServiceImpl(
            LoanRepaymentRepository loanRepaymentRepository,
            LoanRepository loanRepository,
            LoanRepaymentScheduleRepository loanRepaymentScheduleRepository,
            UserRepository userRepository,
            LoanRepaymentMapper loanRepaymentMapper,
            NumberSequenceService numberSequenceService,
            ChartOfAccountRepository chartOfAccountRepository,
            AccountingPostingService accountingPostingService
    ) {
        this.loanRepaymentRepository = loanRepaymentRepository;
        this.loanRepository = loanRepository;
        this.loanRepaymentScheduleRepository = loanRepaymentScheduleRepository;
        this.userRepository = userRepository;
        this.loanRepaymentMapper = loanRepaymentMapper;
        this.numberSequenceService = numberSequenceService;
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.accountingPostingService = accountingPostingService;
    }

    @Override
    @Transactional
    public LoanRepaymentResponse createRepayment(CreateLoanRepaymentRequest request) {
        validateCreateRequest(request);

        Loan loan = loanRepository.findByIdWithLock(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        validateLoanForRepayment(loan);

        User receivedBy = findUserById(request.getReceivedById());
        ChartOfAccount receivedAccount = findReceivedAccount(request.getReceivedAccountId());
        LocalDate paymentDate = request.getPaymentDate() != null ? request.getPaymentDate() : LocalDate.now();
        BigDecimal amountPaid = request.getAmountPaid();

        List<LoanRepaymentSchedule> pendingSchedules = loanRepaymentScheduleRepository
                .findByLoanIdAndStatusesWithLock(loan.getId(), PENDING_STATUSES);

        if (pendingSchedules.isEmpty()) {
            throw new BadRequestException("No pending installments found for this loan");
        }

        List<InstallmentAllocation> allocations = new ArrayList<>();
        BigDecimal remainingAmount = amountPaid;
        Long scheduleId = null;

        for (LoanRepaymentSchedule schedule : pendingSchedules) {
            if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) break;

            if (scheduleId == null) scheduleId = schedule.getId();

            BigDecimal feesDue = schedule.getFeesDue().subtract(schedule.getFeesPaid());
            BigDecimal penaltyDue = schedule.getPenaltyAmount().subtract(schedule.getPenaltyPaid());
            BigDecimal interestDue = schedule.getInterestDue().subtract(schedule.getInterestPaid());
            BigDecimal principalDue = schedule.getPrincipalDue().subtract(schedule.getPrincipalPaid());
            BigDecimal totalDue = feesDue.add(penaltyDue).add(interestDue).add(principalDue);
            BigDecimal totalInstallmentDue = schedule.getTotalDue().add(schedule.getPenaltyAmount());

            if (totalDue.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal paymentForInstallment = remainingAmount.min(totalDue);

            BigDecimal feePayment = paymentForInstallment.min(feesDue);
            paymentForInstallment = paymentForInstallment.subtract(feePayment);

            BigDecimal penaltyPayment = paymentForInstallment.min(penaltyDue);
            paymentForInstallment = paymentForInstallment.subtract(penaltyPayment);

            BigDecimal interestPayment = paymentForInstallment.min(interestDue);
            paymentForInstallment = paymentForInstallment.subtract(interestPayment);

            BigDecimal principalPayment = paymentForInstallment;

            BigDecimal newFeesPaid = schedule.getFeesPaid().add(feePayment);
            BigDecimal newPenaltyPaid = schedule.getPenaltyPaid().add(penaltyPayment);
            BigDecimal newInterestPaid = schedule.getInterestPaid().add(interestPayment);
            BigDecimal newPrincipalPaid = schedule.getPrincipalPaid().add(principalPayment);
            BigDecimal newTotalPaid = newFeesPaid.add(newPenaltyPaid).add(newInterestPaid).add(newPrincipalPaid);

            BigDecimal currentBalanceAfter = schedule.getBalanceAfter() != null ? schedule.getBalanceAfter() : BigDecimal.ZERO;
            BigDecimal paymentApplied = principalPayment.add(interestPayment).add(feePayment).add(penaltyPayment);
            BigDecimal newBalanceAfter = currentBalanceAfter.subtract(paymentApplied).max(BigDecimal.ZERO);

            ScheduleStatus newStatus;
            if (newTotalPaid.compareTo(totalInstallmentDue) >= 0) {
                newStatus = ScheduleStatus.PAID;
            } else if (newTotalPaid.compareTo(BigDecimal.ZERO) > 0) {
                newStatus = ScheduleStatus.PARTIAL;
            } else {
                newStatus = schedule.getStatus();
            }

            schedule.setPrincipalPaid(newPrincipalPaid);
            schedule.setInterestPaid(newInterestPaid);
            schedule.setFeesPaid(newFeesPaid);
            schedule.setPenaltyPaid(newPenaltyPaid);
            schedule.setTotalPaid(newTotalPaid);
            schedule.setBalanceAfter(newBalanceAfter);
            schedule.setStatus(newStatus);
            schedule.setPaymentDate(paymentDate);
            loanRepaymentScheduleRepository.save(schedule);

            allocations.add(new InstallmentAllocation(
                    schedule.getId(),
                    schedule.getInstallmentNumber(),
                    paymentApplied,
                    principalPayment,
                    interestPayment,
                    feePayment,
                    penaltyPayment,
                    newStatus.getDatabaseValue()
            ));

            remainingAmount = remainingAmount.subtract(paymentApplied);
        }

        if (remainingAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new BadRequestException("Payment exceeds outstanding loan balance");
        }

        BigDecimal totalPrincipalPaid = allocations.stream().map(a -> a.principalPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalInterestPaid = allocations.stream().map(a -> a.interestPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalFeesPaid = allocations.stream().map(a -> a.feesPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPenaltyPaid = allocations.stream().map(a -> a.penaltyPaid).reduce(BigDecimal.ZERO, BigDecimal::add);

        String receiptNumber = generateUniqueReceiptNumber(loan);

        LoanRepayment repayment = new LoanRepayment();
        repayment.setLoan(loan);
        if (scheduleId != null) {
            LoanRepaymentSchedule firstSchedule = loanRepaymentScheduleRepository.findById(scheduleId).orElse(null);
            repayment.setSchedule(firstSchedule);
        }
        repayment.setReceiptNumber(receiptNumber);
        repayment.setPaymentDate(paymentDate);
        repayment.setAmountPaid(amountPaid);
        repayment.setPrincipalPaid(totalPrincipalPaid);
        repayment.setInterestPaid(totalInterestPaid);
        repayment.setFeesPaid(totalFeesPaid);
        repayment.setPenaltyPaid(totalPenaltyPaid);
        repayment.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : LoanRepayment.PaymentMethod.CASH);
        repayment.setReceivedAccount(receivedAccount);
        repayment.setReferenceNumber(request.getReferenceNumber());
        repayment.setReceivedBy(receivedBy);
        repayment.setNotes(request.getNotes());

        LoanRepayment saved = loanRepaymentRepository.save(repayment);
        JournalEntry journalEntry = accountingPostingService.postLoanRepayment(saved, receivedAccount);
        saved.setAccountingJournalId(journalEntry.getId());
        saved = loanRepaymentRepository.save(saved);

        updateLoanSummary(loan, paymentDate);

        return loanRepaymentMapper.toResponse(saved);
    }

    private void updateLoanSummary(Loan loan, LocalDate paymentDate) {
        List<LoanRepaymentSchedule> allSchedules = loanRepaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loan.getId());

        int paidInstallments = 0;
        int outstandingInstallments = 0;
        BigDecimal totalPrincipalPaid = BigDecimal.ZERO;
        BigDecimal totalInterestPaid = BigDecimal.ZERO;
        BigDecimal totalFeesPaid = BigDecimal.ZERO;
        BigDecimal totalAmountPaid = BigDecimal.ZERO;
        BigDecimal remainingPrincipal = BigDecimal.ZERO;
        BigDecimal remainingInterest = BigDecimal.ZERO;
        BigDecimal remainingFees = BigDecimal.ZERO;

        for (LoanRepaymentSchedule s : allSchedules) {
            totalPrincipalPaid = totalPrincipalPaid.add(s.getPrincipalPaid());
            totalInterestPaid = totalInterestPaid.add(s.getInterestPaid());
            totalFeesPaid = totalFeesPaid.add(s.getFeesPaid());
            totalAmountPaid = totalAmountPaid.add(s.getTotalPaid());

            remainingPrincipal = remainingPrincipal.add(s.getPrincipalDue().subtract(s.getPrincipalPaid()));
            remainingInterest = remainingInterest.add(s.getInterestDue().subtract(s.getInterestPaid()));
            remainingFees = remainingFees.add(s.getFeesDue().subtract(s.getFeesPaid()));

            if (s.getStatus() == ScheduleStatus.PAID) {
                paidInstallments++;
            } else {
                outstandingInstallments++;
            }
        }

        BigDecimal newLoanBalance = remainingPrincipal.add(remainingInterest).add(remainingFees);

        LoanStatus newStatus = loan.getStatus();
        if (outstandingInstallments == 0) {
            newStatus = LoanStatus.COMPLETED;
        } else if (paidInstallments > 0 && loan.getStatus() == LoanStatus.DISBURSED) {
            newStatus = LoanStatus.ACTIVE;
        }

        loan.setLoanBalance(newLoanBalance);
        loan.setTotalAmountPaid(totalAmountPaid);
        loan.setPrincipalBalance(remainingPrincipal);
        loan.setInterestBalance(remainingInterest);
        loan.setInstallmentsPaid(paidInstallments);
        loan.setInstallmentsOutstanding(outstandingInstallments);
        loan.setLastPaymentDate(paymentDate);
        loan.setStatus(newStatus);
        loanRepository.save(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanRepaymentResponse> getRepaymentsByLoanId(Long loanId, int page, int size) {
        findLoanById(loanId);
        Page<LoanRepayment> repayments = loanRepaymentRepository.findByLoanId(loanId, PaginationUtils.createPageRequest(page, size));
        List<LoanRepaymentResponse> content = repayments.stream()
                .map(loanRepaymentMapper::toResponse)
                .toList();
        return PageResponse.from(repayments, content);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanRepaymentResponse> getRepaymentsWithFilters(
            Long loanId, Long clientId, String paymentMethod,
            LocalDate startDate, LocalDate endDate, String search,
            int page, int size
    ) {
        Page<LoanRepayment> repayments = loanRepaymentRepository.findRepaymentsWithFilters(
                loanId, clientId, paymentMethod, startDate, endDate, search,
                PaginationUtils.createPageRequest(page, size)
        );
        List<LoanRepaymentResponse> content = repayments.stream()
                .map(loanRepaymentMapper::toResponse)
                .toList();
        return PageResponse.from(repayments, content);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanRepaymentResponse getRepaymentById(Long id) {
        return loanRepaymentMapper.toResponse(findRepaymentById(id));
    }

    @Override
    @Transactional
    public void deleteRepayment(Long id) {
        LoanRepayment repayment = findRepaymentById(id);
        loanRepaymentRepository.delete(repayment);
    }

    private Loan findLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private LoanRepayment findRepaymentById(Long id) {
        return loanRepaymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan repayment not found"));
    }

    private User findUserById(Long userId) {
        if (userId == null) {
            throw new BadRequestException("Received by user is required");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ChartOfAccount findReceivedAccount(Long receivedAccountId) {
        if (receivedAccountId != null) {
            return chartOfAccountRepository.findById(receivedAccountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Received account not found"));
        }
        return chartOfAccountRepository.findByCompanyNameAndCode(DEFAULT_COMPANY, DEFAULT_CASH_ACCOUNT_CODE)
                .orElseThrow(() -> new ResourceNotFoundException("Default cash account not found"));
    }

    private void validateLoanForRepayment(Loan loan) {
        if (loan.getStatus() != LoanStatus.ACTIVE && loan.getStatus() != LoanStatus.DISBURSED) {
            throw new BadRequestException("Loan must be active or disbursed to record repayments");
        }
    }

    private void validateCreateRequest(CreateLoanRepaymentRequest request) {
        if (request == null) {
            throw new BadRequestException("Repayment request is required");
        }
        if (request.getLoanId() == null) {
            throw new BadRequestException("Loan is required");
        }
        if (request.getAmountPaid() == null || request.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount paid must be greater than 0");
        }
        if (request.getReceivedById() == null) {
            throw new BadRequestException("Received by user is required");
        }
    }

    private String generateUniqueReceiptNumber(Loan loan) {
        for (int attempt = 0; attempt < 5; attempt++) {
            String receiptNumber = numberSequenceService.generate(
                    NumberSequenceService.RECEIPT_SEQUENCE,
                    loan.getBranch().getId(),
                    new NumberSequenceContext(loan.getLoanNumber(), null)
            );
            if (!loanRepaymentRepository.existsByReceiptNumber(receiptNumber)) {
                return receiptNumber;
            }
        }
        throw new BadRequestException("Unable to generate a unique receipt number");
    }

    private record InstallmentAllocation(
            Long scheduleId,
            Integer installmentNumber,
            BigDecimal paymentApplied,
            BigDecimal principalPaid,
            BigDecimal interestPaid,
            BigDecimal feesPaid,
            BigDecimal penaltyPaid,
            String status
    ) {}
}
