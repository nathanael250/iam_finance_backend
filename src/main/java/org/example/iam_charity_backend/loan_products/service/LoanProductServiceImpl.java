package org.example.iam_charity_backend.loan_products.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_products.dto.request.CreateLoanProductRequest;
import org.example.iam_charity_backend.loan_products.dto.request.UpdateLoanProductRequest;
import org.example.iam_charity_backend.loan_products.dto.response.LoanProductResponse;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct;
import org.example.iam_charity_backend.loan_products.mapper.LoanProductMapper;
import org.example.iam_charity_backend.loan_products.repository.LoanProductRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LoanProductServiceImpl implements LoanProductService {

    private final LoanProductRepository loanProductRepository;
    private final UserRepository userRepository;
    private final LoanProductMapper loanProductMapper;

    public LoanProductServiceImpl(
            LoanProductRepository loanProductRepository,
            UserRepository userRepository,
            LoanProductMapper loanProductMapper
    ) {
        this.loanProductRepository = loanProductRepository;
        this.userRepository = userRepository;
        this.loanProductMapper = loanProductMapper;
    }

    @Override
    @Transactional
    public LoanProductResponse createLoanProduct(CreateLoanProductRequest request) {
        validateCreateRequest(request);
        if (loanProductRepository.existsByName(request.getName())) {
            throw new BadRequestException("Loan product name already exists");
        }
        if (loanProductRepository.existsByCode(request.getCode())) {
            throw new BadRequestException("Loan product code already exists");
        }

        LoanProduct loanProduct = new LoanProduct();
        loanProduct.setName(request.getName());
        loanProduct.setCode(request.getCode());
        loanProduct.setDescription(request.getDescription());
        loanProduct.setNominalInterestRate(request.getNominalInterestRate());
        if (request.getInterestCalculationMethod() != null) {
            loanProduct.setInterestCalculationMethod(request.getInterestCalculationMethod());
        }
        loanProduct.setMinAmount(request.getMinAmount());
        loanProduct.setMaxAmount(request.getMaxAmount());
        loanProduct.setMinTerm(request.getMinTerm());
        loanProduct.setMaxTerm(request.getMaxTerm());
        if (request.getTermUnit() != null) {
            loanProduct.setTermUnit(request.getTermUnit());
        }
        if (request.getDefaultFrequency() != null) {
            loanProduct.setDefaultFrequency(request.getDefaultFrequency());
        }
        if (request.getApplicationFeeType() != null) {
            loanProduct.setApplicationFeeType(request.getApplicationFeeType());
        }
        loanProduct.setApplicationFeeRate(request.getApplicationFeeRate());
        loanProduct.setApplicationFeeFixed(request.getApplicationFeeFixed());
        if (request.getDisbursementFeeType() != null) {
            loanProduct.setDisbursementFeeType(request.getDisbursementFeeType());
        }
        loanProduct.setDisbursementFeeRate(request.getDisbursementFeeRate());
        loanProduct.setDisbursementFeeFixed(request.getDisbursementFeeFixed());
        if (request.getRequiresCollateral() != null) {
            loanProduct.setRequiresCollateral(request.getRequiresCollateral());
        }
        if (request.getRequiresGuarantor() != null) {
            loanProduct.setRequiresGuarantor(request.getRequiresGuarantor());
        }
        if (request.getIsActive() != null) {
            loanProduct.setIsActive(request.getIsActive());
        }
        loanProduct.setCreatedBy(findUserById(request.getCreatedById()));

        return loanProductMapper.toResponse(loanProductRepository.save(loanProduct));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanProductResponse> getAllLoanProducts(int page, int size) {
        Page<LoanProduct> loanProducts = loanProductRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<LoanProductResponse> content = loanProducts.stream()
                .map(loanProductMapper::toResponse)
                .toList();
        return PageResponse.from(loanProducts, content);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanProductResponse getLoanProductById(Long id) {
        return loanProductMapper.toResponse(findLoanProductById(id));
    }

    @Override
    @Transactional
    public LoanProductResponse updateLoanProduct(Long id, UpdateLoanProductRequest request) {
        LoanProduct loanProduct = findLoanProductById(id);
        validateUpdateRequest(id, request);

        if (request.getName() != null) {
            loanProduct.setName(request.getName());
        }
        if (request.getCode() != null) {
            loanProduct.setCode(request.getCode());
        }
        if (request.getDescription() != null) {
            loanProduct.setDescription(request.getDescription());
        }
        if (request.getNominalInterestRate() != null) {
            loanProduct.setNominalInterestRate(request.getNominalInterestRate());
        }
        if (request.getInterestCalculationMethod() != null) {
            loanProduct.setInterestCalculationMethod(request.getInterestCalculationMethod());
        }
        if (request.getMinAmount() != null) {
            loanProduct.setMinAmount(request.getMinAmount());
        }
        if (request.getMaxAmount() != null) {
            loanProduct.setMaxAmount(request.getMaxAmount());
        }
        if (request.getMinTerm() != null) {
            loanProduct.setMinTerm(request.getMinTerm());
        }
        if (request.getMaxTerm() != null) {
            loanProduct.setMaxTerm(request.getMaxTerm());
        }
        if (request.getTermUnit() != null) {
            loanProduct.setTermUnit(request.getTermUnit());
        }
        if (request.getDefaultFrequency() != null) {
            loanProduct.setDefaultFrequency(request.getDefaultFrequency());
        }
        if (request.getApplicationFeeType() != null) {
            loanProduct.setApplicationFeeType(request.getApplicationFeeType());
        }
        if (request.getApplicationFeeRate() != null) {
            loanProduct.setApplicationFeeRate(request.getApplicationFeeRate());
        }
        if (request.getApplicationFeeFixed() != null) {
            loanProduct.setApplicationFeeFixed(request.getApplicationFeeFixed());
        }
        if (request.getDisbursementFeeType() != null) {
            loanProduct.setDisbursementFeeType(request.getDisbursementFeeType());
        }
        if (request.getDisbursementFeeRate() != null) {
            loanProduct.setDisbursementFeeRate(request.getDisbursementFeeRate());
        }
        if (request.getDisbursementFeeFixed() != null) {
            loanProduct.setDisbursementFeeFixed(request.getDisbursementFeeFixed());
        }
        if (request.getRequiresCollateral() != null) {
            loanProduct.setRequiresCollateral(request.getRequiresCollateral());
        }
        if (request.getRequiresGuarantor() != null) {
            loanProduct.setRequiresGuarantor(request.getRequiresGuarantor());
        }
        if (request.getIsActive() != null) {
            loanProduct.setIsActive(request.getIsActive());
        }
        if (request.getUpdatedById() != null) {
            loanProduct.setUpdatedBy(findUserById(request.getUpdatedById()));
        }

        return loanProductMapper.toResponse(loanProductRepository.save(loanProduct));
    }

    @Override
    @Transactional
    public void deleteLoanProduct(Long id) {
        loanProductRepository.delete(findLoanProductById(id));
    }

    private LoanProduct findLoanProductById(Long id) {
        return loanProductRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found"));
    }

    private User findUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validateCreateRequest(CreateLoanProductRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan product request is required");
        }
        if (!hasText(request.getName())) {
            throw new BadRequestException("Loan product name is required");
        }
        if (!hasText(request.getCode())) {
            throw new BadRequestException("Loan product code is required");
        }
        validateRequiredPositive(request.getNominalInterestRate(), "Nominal interest rate is required");
        validateRequiredPositive(request.getMinAmount(), "Minimum amount is required");
        validateRequiredPositive(request.getMaxAmount(), "Maximum amount is required");
        if (request.getMaxAmount().compareTo(request.getMinAmount()) < 0) {
            throw new BadRequestException("Maximum amount must be greater than or equal to minimum amount");
        }
        validateRequiredPositive(request.getMinTerm(), "Minimum term is required");
        validateRequiredPositive(request.getMaxTerm(), "Maximum term is required");
        if (request.getMaxTerm() < request.getMinTerm()) {
            throw new BadRequestException("Maximum term must be greater than or equal to minimum term");
        }
    }

    private void validateUpdateRequest(Long id, UpdateLoanProductRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan product request is required");
        }
        if (request.getName() != null) {
            if (!hasText(request.getName())) {
                throw new BadRequestException("Loan product name cannot be empty");
            }
            if (loanProductRepository.existsByNameAndIdNot(request.getName(), id)) {
                throw new BadRequestException("Loan product name already exists");
            }
        }
        if (request.getCode() != null) {
            if (!hasText(request.getCode())) {
                throw new BadRequestException("Loan product code cannot be empty");
            }
            if (loanProductRepository.existsByCodeAndIdNot(request.getCode(), id)) {
                throw new BadRequestException("Loan product code already exists");
            }
        }
        validateOptionalPositive(request.getNominalInterestRate(), "Nominal interest rate must be greater than 0");
        validateOptionalPositive(request.getMinAmount(), "Minimum amount must be greater than 0");
        validateOptionalPositive(request.getMaxAmount(), "Maximum amount must be greater than 0");
        validateOptionalPositive(request.getMinTerm(), "Minimum term must be greater than 0");
        validateOptionalPositive(request.getMaxTerm(), "Maximum term must be greater than 0");
        if (request.getMinAmount() != null && request.getMaxAmount() != null
                && request.getMaxAmount().compareTo(request.getMinAmount()) < 0) {
            throw new BadRequestException("Maximum amount must be greater than or equal to minimum amount");
        }
        if (request.getMinTerm() != null && request.getMaxTerm() != null
                && request.getMaxTerm() < request.getMinTerm()) {
            throw new BadRequestException("Maximum term must be greater than or equal to minimum term");
        }
    }

    private void validateRequiredPositive(BigDecimal value, String requiredMessage) {
        if (value == null) {
            throw new BadRequestException(requiredMessage);
        }
        validateOptionalPositive(value, requiredMessage.replace("is required", "must be greater than 0"));
    }

    private void validateRequiredPositive(Integer value, String requiredMessage) {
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
}
