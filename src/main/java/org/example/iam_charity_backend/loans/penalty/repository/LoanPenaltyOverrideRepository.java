package org.example.iam_charity_backend.loans.penalty.repository;

import org.example.iam_charity_backend.loans.penalty.entity.LoanPenaltyOverride;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoanPenaltyOverrideRepository extends JpaRepository<LoanPenaltyOverride, Long> {

    Optional<LoanPenaltyOverride> findByLoanId(Long loanId);

    boolean existsByLoanId(Long loanId);

    void deleteByLoanId(Long loanId);
}
