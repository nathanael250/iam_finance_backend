package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.LoanGuarantor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanGuarantorRepository extends JpaRepository<LoanGuarantor, Long> {

    List<LoanGuarantor> findByLoanIdOrderByCreatedAtDesc(Long loanId);
}
