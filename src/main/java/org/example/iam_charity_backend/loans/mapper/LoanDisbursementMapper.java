package org.example.iam_charity_backend.loans.mapper;

import org.example.iam_charity_backend.loans.dto.response.LoanDisbursementResponse;
import org.example.iam_charity_backend.loans.entity.LoanDisbursement;
import org.springframework.stereotype.Component;

@Component
public class LoanDisbursementMapper {

    public LoanDisbursementResponse toResponse(LoanDisbursement disbursement) {
        LoanDisbursementResponse response = new LoanDisbursementResponse();
        response.setId(disbursement.getId());
        response.setLoanId(disbursement.getLoan().getId());
        response.setLoanNumber(disbursement.getLoan().getLoanNumber());
        response.setAmount(disbursement.getAmount());
        response.setDisbursementDate(disbursement.getDisbursementDate());
        response.setPaymentMethod(disbursement.getPaymentMethod());
        if (disbursement.getSourceAccount() != null) {
            response.setSourceAccountId(disbursement.getSourceAccount().getId());
            response.setSourceAccountName(disbursement.getSourceAccount().getName());
        }
        response.setAccountingJournalId(disbursement.getAccountingJournalId());
        response.setReferenceNumber(disbursement.getReferenceNumber());
        response.setNotes(disbursement.getNotes());
        response.setDisbursedById(disbursement.getDisbursedBy().getId());
        response.setDisbursedByName(disbursement.getDisbursedBy().getName());
        response.setCreatedAt(disbursement.getCreatedAt());
        return response;
    }
}
