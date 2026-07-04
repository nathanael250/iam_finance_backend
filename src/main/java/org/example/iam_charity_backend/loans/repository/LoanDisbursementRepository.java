package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.LoanDisbursement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanDisbursementRepository extends JpaRepository<LoanDisbursement, Long> {

    List<LoanDisbursement> findByLoanIdOrderByDisbursementDateDesc(Long loanId);
}
