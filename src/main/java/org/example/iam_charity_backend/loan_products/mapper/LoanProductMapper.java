package org.example.iam_charity_backend.loan_products.mapper;

import org.example.iam_charity_backend.loan_products.dto.response.LoanProductResponse;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct;
import org.springframework.stereotype.Component;

@Component
public class LoanProductMapper {

    public LoanProductResponse toResponse(LoanProduct loanProduct) {
        LoanProductResponse response = new LoanProductResponse();
        response.setId(loanProduct.getId());
        response.setName(loanProduct.getName());
        response.setCode(loanProduct.getCode());
        response.setDescription(loanProduct.getDescription());
        response.setNominalInterestRate(loanProduct.getNominalInterestRate());
        response.setInterestCalculationMethod(loanProduct.getInterestCalculationMethod());
        response.setMinAmount(loanProduct.getMinAmount());
        response.setMaxAmount(loanProduct.getMaxAmount());
        response.setMinTerm(loanProduct.getMinTerm());
        response.setMaxTerm(loanProduct.getMaxTerm());
        response.setTermUnit(loanProduct.getTermUnit());
        response.setDefaultFrequency(loanProduct.getDefaultFrequency());
        response.setApplicationFeeType(loanProduct.getApplicationFeeType());
        response.setApplicationFeeRate(loanProduct.getApplicationFeeRate());
        response.setApplicationFeeFixed(loanProduct.getApplicationFeeFixed());
        response.setDisbursementFeeType(loanProduct.getDisbursementFeeType());
        response.setDisbursementFeeRate(loanProduct.getDisbursementFeeRate());
        response.setDisbursementFeeFixed(loanProduct.getDisbursementFeeFixed());
        response.setRequiresCollateral(loanProduct.getRequiresCollateral());
        response.setRequiresGuarantor(loanProduct.getRequiresGuarantor());
        response.setIsActive(loanProduct.getIsActive());
        if (loanProduct.getCreatedBy() != null) {
            response.setCreatedById(loanProduct.getCreatedBy().getId());
            response.setCreatedByName(loanProduct.getCreatedBy().getName());
        }
        if (loanProduct.getUpdatedBy() != null) {
            response.setUpdatedById(loanProduct.getUpdatedBy().getId());
            response.setUpdatedByName(loanProduct.getUpdatedBy().getName());
        }
        response.setCreatedAt(loanProduct.getCreatedAt());
        response.setUpdatedAt(loanProduct.getUpdatedAt());
        return response;
    }
}
