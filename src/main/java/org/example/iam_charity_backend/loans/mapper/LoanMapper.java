package org.example.iam_charity_backend.loans.mapper;

import org.example.iam_charity_backend.loans.dto.response.LoanApprovalHistoryResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentScheduleResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanResponse;
import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.LoanApprovalHistory;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class LoanMapper {

    public LoanResponse toResponse(Loan loan) {
        LoanResponse response = new LoanResponse();
        response.setId(loan.getId());
        response.setBranchId(loan.getBranch().getId());
        response.setBranchName(loan.getBranch().getName());
        setBorrowerSummary(response, loan.getBorrower());
        if (loan.getLoanProduct() != null) {
            response.setLoanProductId(loan.getLoanProduct().getId());
            response.setLoanProductName(loan.getLoanProduct().getName());
        }
        response.setLoanNumber(loan.getLoanNumber());
        response.setLoanAccount(loan.getLoanAccount());
        response.setLoanPurpose(loan.getLoanPurpose());
        response.setEconomicSector(loan.getEconomicSector());
        response.setAppliedAmount(loan.getAppliedAmount());
        response.setApprovedAmount(loan.getApprovedAmount());
        response.setDisbursedAmount(loan.getDisbursedAmount());
        response.setInterestRate(loan.getInterestRate());
        response.setInterestRateMethod(loan.getInterestRateMethod());
        response.setCurrency(loan.getCurrency());
        response.setLoanTermMonths(loan.getLoanTermMonths());
        response.setMaturityDate(loan.getMaturityDate());
        response.setRepaymentFrequency(loan.getRepaymentFrequency());
        response.setStatus(loan.getStatus());
        if (loan.getLoanOfficer() != null) {
            response.setLoanOfficerId(loan.getLoanOfficer().getId());
            response.setLoanOfficerName(loan.getLoanOfficer().getName());
        }
        if (loan.getApprovedBy() != null) {
            response.setApprovedById(loan.getApprovedBy().getId());
            response.setApprovedByName(loan.getApprovedBy().getName());
        }
        if (loan.getSubmittedBy() != null) {
            response.setSubmittedById(loan.getSubmittedBy().getId());
            response.setSubmittedByName(loan.getSubmittedBy().getName());
        }
        if (loan.getDisbursedBy() != null) {
            response.setDisbursedById(loan.getDisbursedBy().getId());
            response.setDisbursedByName(loan.getDisbursedBy().getName());
        }
        if (loan.getReturnedBy() != null) {
            response.setReturnedById(loan.getReturnedBy().getId());
            response.setReturnedByName(loan.getReturnedBy().getName());
        }
        response.setApplicationDate(loan.getApplicationDate());
        response.setApprovalDate(loan.getApprovalDate());
        response.setSubmittedAt(loan.getSubmittedAt());
        response.setDisbursementDate(loan.getDisbursementDate());
        response.setReturnedAt(loan.getReturnedAt());
        response.setFirstRepaymentDate(loan.getFirstRepaymentDate());
        response.setLastPaymentDate(loan.getLastPaymentDate());
        response.setTotalAmountPaid(loan.getTotalAmountPaid());
        response.setLoanBalance(loan.getLoanBalance());
        response.setPrincipalBalance(loan.getPrincipalBalance());
        response.setInterestBalance(loan.getInterestBalance());
        response.setInstallmentsPaid(loan.getInstallmentsPaid());
        response.setInstallmentsOutstanding(loan.getInstallmentsOutstanding());
        response.setNotes(loan.getNotes());
        response.setReturnReason(loan.getReturnReason());
        response.setCreatedAt(loan.getCreatedAt());
        response.setUpdatedAt(loan.getUpdatedAt());
        return response;
    }

    private void setBorrowerSummary(LoanResponse response, Borrower borrower) {
        response.setBorrowerId(borrower.getId());
        response.setBorrowerName(Stream.of(borrower.getFirstName(), borrower.getLastName())
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining(" ")));
        response.setBorrowerClientNumber(borrower.getClientNumber());
        response.setBorrowerDateOfBirth(borrower.getDateOfBirth());
        response.setBorrowerAge(calculateAge(borrower.getDateOfBirth()));
        response.setBorrowerBusinessName(borrower.getBusinessName());
        response.setBorrowerWorkingStatus(borrower.getWorkingStatus());
        response.setBorrowerOccupation(borrower.getOccupation());
        response.setBorrowerMonthlyIncome(borrower.getMonthlyIncome());
        response.setBorrowerAddress(borrower.getAddress());
        response.setBorrowerCity(borrower.getCity());
        response.setBorrowerProvinceState(borrower.getProvinceState());
        response.setBorrowerCountry(borrower.getCountry());
        response.setBorrowerLocation(formatLocation(borrower));
    }

    private Integer calculateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now())) {
            return null;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    private String formatLocation(Borrower borrower) {
        String location = Stream.of(
                        borrower.getAddress(),
                        borrower.getCity(),
                        borrower.getProvinceState(),
                        borrower.getCountry()
                )
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .collect(Collectors.joining(", "));
        return location.isBlank() ? null : location;
    }

    public LoanApprovalHistoryResponse toHistoryResponse(LoanApprovalHistory history) {
        LoanApprovalHistoryResponse response = new LoanApprovalHistoryResponse();
        response.setId(history.getId());
        response.setLoanId(history.getLoan().getId());
        response.setLoanNumber(history.getLoan().getLoanNumber());
        response.setAction(history.getAction());
        response.setRemarks(history.getRemarks());
        response.setPerformedById(history.getPerformedBy().getId());
        response.setPerformedByName(history.getPerformedBy().getName());
        response.setCreatedAt(history.getCreatedAt());
        return response;
    }

    public LoanRepaymentScheduleResponse toRepaymentScheduleResponse(LoanRepaymentSchedule schedule) {
        LoanRepaymentScheduleResponse response = new LoanRepaymentScheduleResponse();
        response.setId(schedule.getId());
        response.setLoanId(schedule.getLoan().getId());
        response.setInstallmentNumber(schedule.getInstallmentNumber());
        response.setDueDate(schedule.getDueDate());
        response.setPrincipalDue(schedule.getPrincipalDue());
        response.setInterestDue(schedule.getInterestDue());
        response.setFeesDue(schedule.getFeesDue());
        response.setPenaltyAmount(schedule.getPenaltyAmount());
        response.setTotalDue(schedule.getTotalDue());
        response.setPrincipalPaid(schedule.getPrincipalPaid());
        response.setInterestPaid(schedule.getInterestPaid());
        response.setFeesPaid(schedule.getFeesPaid());
        response.setPenaltyPaid(schedule.getPenaltyPaid());
        response.setTotalPaid(schedule.getTotalPaid());
        response.setBalanceAfter(schedule.getBalanceAfter());
        response.setStatus(schedule.getStatus());
        response.setPaymentDate(schedule.getPaymentDate());
        response.setDaysOverdue(schedule.getDaysOverdue());
        response.setNotes(schedule.getNotes());
        response.setCreatedAt(schedule.getCreatedAt());
        response.setUpdatedAt(schedule.getUpdatedAt());
        return response;
    }
}
