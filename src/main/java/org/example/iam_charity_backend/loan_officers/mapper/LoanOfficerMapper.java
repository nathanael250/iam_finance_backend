package org.example.iam_charity_backend.loan_officers.mapper;

import org.example.iam_charity_backend.loan_officers.dto.response.LoanOfficerResponse;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer;
import org.springframework.stereotype.Component;

@Component
public class LoanOfficerMapper {

    public LoanOfficerResponse toResponse(LoanOfficer loanOfficer) {
        LoanOfficerResponse response = new LoanOfficerResponse();
        response.setId(loanOfficer.getId());
        if (loanOfficer.getUser() != null) {
            response.setUserId(loanOfficer.getUser().getId());
            response.setUserName(loanOfficer.getUser().getName());
        }
        if (loanOfficer.getBranch() != null) {
            response.setBranchId(loanOfficer.getBranch().getId());
            response.setBranchName(loanOfficer.getBranch().getName());
        }
        response.setFirstName(loanOfficer.getFirstName());
        response.setLastName(loanOfficer.getLastName());
        response.setPhone(loanOfficer.getPhone());
        response.setStatus(loanOfficer.getStatus());
        response.setCreatedAt(loanOfficer.getCreatedAt());
        response.setUpdatedAt(loanOfficer.getUpdatedAt());
        return response;
    }
}
