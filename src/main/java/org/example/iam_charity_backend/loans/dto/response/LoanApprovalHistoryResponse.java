package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.entity.LoanApprovalHistory.LoanApprovalAction;

import java.time.LocalDateTime;

@Getter
@Setter
public class LoanApprovalHistoryResponse {

    private Long id;
    private Long loanId;
    private String loanNumber;
    private LoanApprovalAction action;
    private String remarks;
    private Long performedById;
    private String performedByName;
    private LocalDateTime createdAt;
}
