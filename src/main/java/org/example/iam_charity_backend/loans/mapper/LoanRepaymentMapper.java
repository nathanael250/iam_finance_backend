package org.example.iam_charity_backend.loans.mapper;

import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentResponse;
import org.example.iam_charity_backend.loans.entity.LoanRepayment;
import org.springframework.stereotype.Component;

@Component
public class LoanRepaymentMapper {

    public LoanRepaymentResponse toResponse(LoanRepayment repayment) {
        LoanRepaymentResponse response = new LoanRepaymentResponse();
        response.setId(repayment.getId());
        response.setLoanId(repayment.getLoan().getId());
        response.setLoanNumber(repayment.getLoan().getLoanNumber());
        if (repayment.getSchedule() != null) {
            response.setScheduleId(repayment.getSchedule().getId());
            response.setInstallmentNumber(repayment.getSchedule().getInstallmentNumber());
        }
        response.setReceiptNumber(repayment.getReceiptNumber());
        response.setPaymentDate(repayment.getPaymentDate());
        response.setAmountPaid(repayment.getAmountPaid());
        response.setPrincipalPaid(repayment.getPrincipalPaid());
        response.setInterestPaid(repayment.getInterestPaid());
        response.setFeesPaid(repayment.getFeesPaid());
        response.setPenaltyPaid(repayment.getPenaltyPaid());
        response.setPaymentMethod(repayment.getPaymentMethod());
        if (repayment.getReceivedAccount() != null) {
            response.setReceivedAccountId(repayment.getReceivedAccount().getId());
            response.setReceivedAccountName(repayment.getReceivedAccount().getName());
        }
        response.setAccountingJournalId(repayment.getAccountingJournalId());
        response.setReferenceNumber(repayment.getReferenceNumber());
        response.setReceivedById(repayment.getReceivedBy().getId());
        response.setReceivedByName(repayment.getReceivedBy().getName());
        response.setNotes(repayment.getNotes());
        response.setCreatedAt(repayment.getCreatedAt());
        response.setUpdatedAt(repayment.getUpdatedAt());
        return response;
    }
}
