package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanDisbursementRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanDisbursementResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanDisbursement;
import org.example.iam_charity_backend.loans.mapper.LoanDisbursementMapper;
import org.example.iam_charity_backend.loans.repository.LoanDisbursementRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanDisbursementServiceImpl implements LoanDisbursementService {

    private final LoanDisbursementRepository loanDisbursementRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final LoanDisbursementMapper loanDisbursementMapper;

    public LoanDisbursementServiceImpl(
            LoanDisbursementRepository loanDisbursementRepository,
            LoanRepository loanRepository,
            UserRepository userRepository,
            LoanDisbursementMapper loanDisbursementMapper
    ) {
        this.loanDisbursementRepository = loanDisbursementRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.loanDisbursementMapper = loanDisbursementMapper;
    }

    @Override
    @Transactional
    public LoanDisbursementResponse createDisbursement(CreateLoanDisbursementRequest request) {
        validateCreateRequest(request);
        Loan loan = findLoanById(request.getLoanId());
        validateLoanForDisbursement(loan);

        User disbursedBy = findUserById(request.getDisbursedById());
        BigDecimal amount = request.getAmount();
        validateDisbursementAmount(loan, amount);

        LocalDateTime disbursementDate = request.getDisbursementDate() != null
                ? request.getDisbursementDate()
                : LocalDateTime.now();

        LoanDisbursement disbursement = new LoanDisbursement();
        disbursement.setLoan(loan);
        disbursement.setAmount(amount);
        disbursement.setDisbursementDate(disbursementDate);
        disbursement.setPaymentMethod(
                request.getPaymentMethod() != null
                        ? request.getPaymentMethod()
                        : LoanDisbursement.DisbursementPaymentMethod.CASH
        );
        disbursement.setReferenceNumber(request.getReferenceNumber());
        disbursement.setNotes(request.getNotes());
        disbursement.setDisbursedBy(disbursedBy);

        LoanDisbursement saved = loanDisbursementRepository.save(disbursement);

        loan.setStatus(LoanStatus.DISBURSED);
        loan.setDisbursedAmount(amount);
        loan.setDisbursementDate(disbursementDate);
        loanRepository.save(loan);

        return loanDisbursementMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanDisbursementResponse getDisbursementById(Long id) {
        return loanDisbursementMapper.toResponse(findDisbursementById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDisbursementResponse> getDisbursementsByLoanId(Long loanId) {
        findLoanById(loanId);
        return loanDisbursementRepository.findByLoanIdOrderByDisbursementDateDesc(loanId).stream()
                .map(loanDisbursementMapper::toResponse)
                .toList();
    }

    private Loan findLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private LoanDisbursement findDisbursementById(Long id) {
        return loanDisbursementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan disbursement not found"));
    }

    private User findUserById(Long userId) {
        if (userId == null) {
            throw new BadRequestException("Disbursed by user is required");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validateLoanForDisbursement(Loan loan) {
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new BadRequestException("Only approved loans can be disbursed");
        }
    }

    private void validateDisbursementAmount(Loan loan, BigDecimal amount) {
        BigDecimal approvedAmount = loan.getApprovedAmount();
        if (approvedAmount != null && amount.compareTo(approvedAmount) != 0) {
            throw new BadRequestException(
                    "Disbursement amount must match the approved amount of " + approvedAmount
            );
        }
    }

    private void validateCreateRequest(CreateLoanDisbursementRequest request) {
        if (request == null) {
            throw new BadRequestException("Disbursement request is required");
        }
        if (request.getLoanId() == null) {
            throw new BadRequestException("Loan is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be greater than 0");
        }
        if (request.getDisbursedById() == null) {
            throw new BadRequestException("Disbursed by user is required");
        }
    }
}
