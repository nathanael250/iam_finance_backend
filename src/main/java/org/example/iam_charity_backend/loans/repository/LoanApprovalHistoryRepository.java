package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.LoanApprovalHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanApprovalHistoryRepository extends JpaRepository<LoanApprovalHistory, Long> {

    Page<LoanApprovalHistory> findByLoanId(Long loanId, Pageable pageable);

    List<LoanApprovalHistory> findByLoanIdOrderByCreatedAtAsc(Long loanId);
}
