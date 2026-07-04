package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.example.iam_charity_backend.borrowers.repository.BorrowerRepository;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.disbursers.entity.Disburser;
import org.example.iam_charity_backend.disbursers.repository.DisburserRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct;
import org.example.iam_charity_backend.loan_products.repository.LoanProductRepository;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanRequest;
import org.example.iam_charity_backend.loans.dto.request.LoanStatusActionRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateLoanRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanApprovalHistoryResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentScheduleResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanResponse;
import org.example.iam_charity_backend.loans.dto.response.NextLoanNumberResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanApprovalHistory;
import org.example.iam_charity_backend.loans.entity.LoanApprovalHistory.LoanApprovalAction;
import org.example.iam_charity_backend.loans.mapper.LoanMapper;
import org.example.iam_charity_backend.loans.repository.LoanApprovalHistoryRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceContext;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceService;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanServiceImpl implements LoanService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoanServiceImpl.class);

    private final LoanRepository loanRepository;
    private final LoanApprovalHistoryRepository loanApprovalHistoryRepository;
    private final LoanRepaymentScheduleRepository loanRepaymentScheduleRepository;
    private final BranchRepository branchRepository;
    private final BorrowerRepository borrowerRepository;
    private final LoanProductRepository loanProductRepository;
    private final UserRepository userRepository;
    private final DisburserRepository disburserRepository;
    private final LoanMapper loanMapper;
    private final NumberSequenceService numberSequenceService;
    private final RepaymentScheduleGenerator repaymentScheduleGenerator;

    public LoanServiceImpl(
            LoanRepository loanRepository,
            LoanApprovalHistoryRepository loanApprovalHistoryRepository,
            LoanRepaymentScheduleRepository loanRepaymentScheduleRepository,
            BranchRepository branchRepository,
            BorrowerRepository borrowerRepository,
            LoanProductRepository loanProductRepository,
            UserRepository userRepository,
            DisburserRepository disburserRepository,
            LoanMapper loanMapper,
            NumberSequenceService numberSequenceService,
            RepaymentScheduleGenerator repaymentScheduleGenerator
    ) {
        this.loanRepository = loanRepository;
        this.loanApprovalHistoryRepository = loanApprovalHistoryRepository;
        this.loanRepaymentScheduleRepository = loanRepaymentScheduleRepository;
        this.branchRepository = branchRepository;
        this.borrowerRepository = borrowerRepository;
        this.loanProductRepository = loanProductRepository;
        this.userRepository = userRepository;
        this.disburserRepository = disburserRepository;
        this.loanMapper = loanMapper;
        this.numberSequenceService = numberSequenceService;
        this.repaymentScheduleGenerator = repaymentScheduleGenerator;
    }

    @Override
    @Transactional
    public LoanResponse createLoan(CreateLoanRequest request) {
        validateCreateRequest(request);
        Branch branch = findBranchById(request.getBranchId());
        Borrower borrower = findBorrowerById(request.getBorrowerId());
        User loanOfficer = findUserById(request.getLoanOfficerId());
        String loanNumber = generateUniqueLoanNumber(branch, borrower, loanOfficer);
        String loanAccount = generateLoanAccount(loanNumber);
        if (loanRepository.existsByLoanAccount(loanAccount)) {
            throw new BadRequestException("Loan account already exists");
        }

        LoanProduct loanProduct = findLoanProductById(request.getLoanProductId());
        validateLoanProductRules(loanProduct, request.getAppliedAmount(), request.getLoanTermMonths());

        Loan loan = new Loan();
        loan.setBranch(branch);
        loan.setBorrower(borrower);
        loan.setLoanProduct(loanProduct);
        loan.setLoanNumber(loanNumber);
        loan.setLoanAccount(loanAccount);
        loan.setLoanPurpose(request.getLoanPurpose());
        if (request.getEconomicSector() != null) {
            loan.setEconomicSector(request.getEconomicSector());
        }
        loan.setAppliedAmount(request.getAppliedAmount());
        loan.setApprovedAmount(request.getApprovedAmount());
        loan.setInterestRate(request.getInterestRate());
        if (request.getInterestRateMethod() != null) {
            loan.setInterestRateMethod(request.getInterestRateMethod());
        }
        if (hasText(request.getCurrency())) {
            loan.setCurrency(request.getCurrency());
        }
        loan.setLoanTermMonths(request.getLoanTermMonths());
        loan.setMaturityDate(request.getMaturityDate());
        if (request.getRepaymentFrequency() != null) {
            loan.setRepaymentFrequency(request.getRepaymentFrequency());
        }
        if (request.getStatus() != null) {
            loan.setStatus(request.getStatus());
        }
        loan.setLoanOfficer(loanOfficer);
        if (request.getDisbursedById() != null) {
            loan.setDisbursedBy(findDisburserById(request.getDisbursedById()));
        }
        loan.setFirstRepaymentDate(request.getFirstRepaymentDate());
        loan.setNotes(request.getNotes());

        return loanMapper.toResponse(loanRepository.save(loan));
    }

    @Override
    @Transactional(readOnly = true)
    public NextLoanNumberResponse getNextLoanNumber(Long borrowerId, Long branchId, Long loanOfficerId) {
        Borrower borrower = borrowerId == null ? null : findBorrowerById(borrowerId);
        User loanOfficer = loanOfficerId == null ? null : findUserById(loanOfficerId);
        NextLoanNumberResponse response = new NextLoanNumberResponse();
        response.setLoanNumber(numberSequenceService.preview(
                NumberSequenceService.LOAN_SEQUENCE,
                branchId,
                buildNumberSequenceContext(borrower, loanOfficer)
        ).getNextNumber());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanResponse> getAllLoans(int page, int size) {
        Page<Loan> loans = loanRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<LoanResponse> content = loans.stream()
                .map(loanMapper::toResponse)
                .toList();
        return PageResponse.from(loans, content);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long id) {
        return loanMapper.toResponse(findLoanById(id));
    }

    @Override
    @Transactional
    public LoanResponse updateLoan(Long id, UpdateLoanRequest request) {
        Loan loan = findLoanById(id);
        validateUpdateRequest(id, request);

        if (request.getBranchId() != null) {
            loan.setBranch(findBranchById(request.getBranchId()));
        }
        if (request.getBorrowerId() != null) {
            loan.setBorrower(findBorrowerById(request.getBorrowerId()));
        }
        if (request.getLoanProductId() != null) {
            loan.setLoanProduct(findLoanProductById(request.getLoanProductId()));
        }
        if (request.getLoanPurpose() != null) {
            loan.setLoanPurpose(request.getLoanPurpose());
        }
        if (request.getEconomicSector() != null) {
            loan.setEconomicSector(request.getEconomicSector());
        }
        if (request.getAppliedAmount() != null) {
            loan.setAppliedAmount(request.getAppliedAmount());
        }
        if (request.getApprovedAmount() != null) {
            loan.setApprovedAmount(request.getApprovedAmount());
        }
        if (request.getDisbursedAmount() != null) {
            loan.setDisbursedAmount(request.getDisbursedAmount());
        }
        if (request.getInterestRate() != null) {
            loan.setInterestRate(request.getInterestRate());
        }
        if (request.getInterestRateMethod() != null) {
            loan.setInterestRateMethod(request.getInterestRateMethod());
        }
        if (request.getCurrency() != null) {
            loan.setCurrency(request.getCurrency());
        }
        if (request.getLoanTermMonths() != null) {
            loan.setLoanTermMonths(request.getLoanTermMonths());
        }
        if (request.getMaturityDate() != null) {
            loan.setMaturityDate(request.getMaturityDate());
        }
        if (request.getRepaymentFrequency() != null) {
            loan.setRepaymentFrequency(request.getRepaymentFrequency());
        }
        if (request.getStatus() != null) {
            loan.setStatus(request.getStatus());
        }
        if (request.getLoanOfficerId() != null) {
            loan.setLoanOfficer(findUserById(request.getLoanOfficerId()));
        }
        if (request.getApprovedById() != null) {
            loan.setApprovedBy(findUserById(request.getApprovedById()));
        }
        if (request.getDisbursedById() != null) {
            loan.setDisbursedBy(findDisburserById(request.getDisbursedById()));
        }
        if (request.getFirstRepaymentDate() != null) {
            loan.setFirstRepaymentDate(request.getFirstRepaymentDate());
        }
        if (request.getLastPaymentDate() != null) {
            loan.setLastPaymentDate(request.getLastPaymentDate());
        }
        if (request.getNotes() != null) {
            loan.setNotes(request.getNotes());
        }

        validateLoanProductRules(loan.getLoanProduct(), loan.getAppliedAmount(), loan.getLoanTermMonths());
        return loanMapper.toResponse(loanRepository.save(loan));
    }

    @Override
    @Transactional
    public void deleteLoan(Long id) {
        loanRepository.delete(findLoanById(id));
    }

    @Override
    @Transactional
    public LoanResponse submitLoanForReview(Long id, LoanStatusActionRequest request) {
        Loan loan = findLoanById(id);
        User performer = validateActionRequest(request);
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("Only pending loans can be submitted for review");
        }
        loan.setStatus(LoanStatus.UNDER_REVIEW);
        Loan savedLoan = loanRepository.save(loan);
        createHistory(savedLoan, LoanApprovalAction.SUBMITTED, request.getRemarks(), performer);
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional
    public LoanResponse approveLoan(Long id, LoanStatusActionRequest request) {
        Loan loan = findLoanById(id);
        User performer = validateActionRequest(request);
        if (loan.getStatus() != LoanStatus.UNDER_REVIEW) {
            throw new BadRequestException("Only loans under review can be approved");
        }

        BigDecimal approvedAmount = request.getApprovedAmount() == null
                ? loan.getAppliedAmount()
                : request.getApprovedAmount();
        validatePositive(approvedAmount, "Approved amount must be greater than 0");

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedAmount(approvedAmount);
        loan.setApprovedBy(performer);
        loan.setApprovalDate(LocalDateTime.now());
        if (request.getMaturityDate() != null) {
            loan.setMaturityDate(request.getMaturityDate());
        }
        if (request.getFirstRepaymentDate() != null) {
            loan.setFirstRepaymentDate(request.getFirstRepaymentDate());
        }

        Loan savedLoan = loanRepository.save(loan);
        try {
            repaymentScheduleGenerator.generate(savedLoan);
        } catch (RuntimeException exception) {
            LOGGER.error(
                    "Failed to generate repayment schedule while approving loanId={}, loanNumber={}, loanAccount={}, approvedAmount={}, interestRate={}, termMonths={}, frequency={}",
                    savedLoan.getId(),
                    savedLoan.getLoanNumber(),
                    savedLoan.getLoanAccount(),
                    savedLoan.getApprovedAmount(),
                    savedLoan.getInterestRate(),
                    savedLoan.getLoanTermMonths(),
                    savedLoan.getRepaymentFrequency(),
                    exception
            );
            throw exception;
        }
        createHistory(savedLoan, LoanApprovalAction.APPROVED, request.getRemarks(), performer);
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional
    public LoanResponse rejectLoan(Long id, LoanStatusActionRequest request) {
        Loan loan = findLoanById(id);
        User performer = validateActionRequest(request);
        if (loan.getStatus() != LoanStatus.PENDING && loan.getStatus() != LoanStatus.UNDER_REVIEW) {
            throw new BadRequestException("Only pending or under review loans can be rejected");
        }
        loan.setStatus(LoanStatus.REJECTED);
        Loan savedLoan = loanRepository.save(loan);
        createHistory(savedLoan, LoanApprovalAction.REJECTED, request.getRemarks(), performer);
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanRepaymentScheduleResponse> getRepaymentSchedules(Long loanId) {
        findLoanById(loanId);
        return loanRepaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId).stream()
                .map(loanMapper::toRepaymentScheduleResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanApprovalHistoryResponse> getApprovalHistory(Long loanId, int page, int size) {
        findLoanById(loanId);
        Page<LoanApprovalHistory> history = loanApprovalHistoryRepository.findByLoanId(
                loanId,
                PaginationUtils.createPageRequest(page, size)
        );
        List<LoanApprovalHistoryResponse> content = history.stream()
                .map(loanMapper::toHistoryResponse)
                .toList();
        return PageResponse.from(history, content);
    }

    private Loan findLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private Branch findBranchById(Long branchId) {
        if (branchId == null) {
            throw new BadRequestException("Branch is required");
        }
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private Borrower findBorrowerById(Long borrowerId) {
        if (borrowerId == null) {
            throw new BadRequestException("Borrower is required");
        }
        return borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));
    }

    private LoanProduct findLoanProductById(Long loanProductId) {
        if (loanProductId == null) {
            throw new BadRequestException("Loan product is required");
        }
        return loanProductRepository.findById(loanProductId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found"));
    }

    private User findUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Disburser findDisburserById(Long disburserId) {
        if (disburserId == null) {
            return null;
        }
        return disburserRepository.findById(disburserId)
                .orElseThrow(() -> new ResourceNotFoundException("Disburser not found"));
    }

    private User validateActionRequest(LoanStatusActionRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan action request is required");
        }
        if (request.getPerformedById() == null) {
            throw new BadRequestException("Performed by user is required");
        }
        return findUserById(request.getPerformedById());
    }

    private void createHistory(Loan loan, LoanApprovalAction action, String remarks, User performer) {
        LoanApprovalHistory history = new LoanApprovalHistory();
        history.setLoan(loan);
        history.setAction(action);
        history.setRemarks(remarks);
        history.setPerformedBy(performer);
        loanApprovalHistoryRepository.save(history);
    }

    private void validateCreateRequest(CreateLoanRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan request is required");
        }
        validatePositive(request.getAppliedAmount(), "Applied amount is required");
        validatePositive(request.getInterestRate(), "Interest rate is required");
        validatePositive(request.getLoanTermMonths(), "Loan term is required");
    }

    private void validateUpdateRequest(Long id, UpdateLoanRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan request is required");
        }
        validateOptionalPositive(request.getAppliedAmount(), "Applied amount must be greater than 0");
        validateOptionalPositive(request.getApprovedAmount(), "Approved amount must be greater than 0");
        validateOptionalPositive(request.getDisbursedAmount(), "Disbursed amount must be greater than 0");
        validateOptionalPositive(request.getInterestRate(), "Interest rate must be greater than 0");
        validateOptionalPositive(request.getLoanTermMonths(), "Loan term must be greater than 0");
    }

    private void validateLoanProductRules(LoanProduct loanProduct, BigDecimal amount, Integer term) {
        if (loanProduct.getIsActive() == null || !loanProduct.getIsActive()) {
            throw new BadRequestException("Loan product is inactive");
        }
        if (amount.compareTo(loanProduct.getMinAmount()) < 0 || amount.compareTo(loanProduct.getMaxAmount()) > 0) {
            throw new BadRequestException("Applied amount is outside loan product limits");
        }
        if (term < loanProduct.getMinTerm() || term > loanProduct.getMaxTerm()) {
            throw new BadRequestException("Loan term is outside loan product limits");
        }
    }

    private void validatePositive(BigDecimal value, String requiredMessage) {
        if (value == null) {
            throw new BadRequestException(requiredMessage);
        }
        validateOptionalPositive(value, requiredMessage.replace("is required", "must be greater than 0"));
    }

    private void validatePositive(Integer value, String requiredMessage) {
        if (value == null) {
            throw new BadRequestException(requiredMessage);
        }
        validateOptionalPositive(value, requiredMessage.replace("is required", "must be greater than 0"));
    }

    private void validateOptionalPositive(BigDecimal value, String message) {
        if (value != null && value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(message);
        }
    }

    private void validateOptionalPositive(Integer value, String message) {
        if (value != null && value <= 0) {
            throw new BadRequestException(message);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String generateLoanAccount(String loanNumber) {
        String normalizedLoanNumber = loanNumber.trim();
        String loanAccount = normalizedLoanNumber.startsWith("LN-")
                ? "LA-" + normalizedLoanNumber.substring(3)
                : "LA-" + normalizedLoanNumber;
        if (loanAccount.length() > 30) {
            throw new BadRequestException("Generated loan account must be 30 characters or fewer");
        }
        return loanAccount;
    }

    private String generateUniqueLoanNumber(Branch branch, Borrower borrower, User loanOfficer) {
        for (int attempt = 0; attempt < 5; attempt++) {
            String loanNumber = numberSequenceService.generate(
                    NumberSequenceService.LOAN_SEQUENCE,
                    branch.getId(),
                    buildNumberSequenceContext(borrower, loanOfficer)
            );
            if (!loanRepository.existsByLoanNumber(loanNumber)) {
                return loanNumber;
            }
        }
        throw new BadRequestException("Unable to generate a unique loan number");
    }

    private NumberSequenceContext buildNumberSequenceContext(Borrower borrower, User loanOfficer) {
        String borrowerUniqueNumber = borrower == null ? null : borrower.getClientNumber();
        String staffId = loanOfficer == null ? null : String.valueOf(loanOfficer.getId());
        return new NumberSequenceContext(borrowerUniqueNumber, staffId);
    }
}
