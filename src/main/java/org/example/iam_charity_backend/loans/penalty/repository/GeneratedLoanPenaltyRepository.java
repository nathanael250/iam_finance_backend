package org.example.iam_charity_backend.loans.penalty.repository;

import org.example.iam_charity_backend.loans.penalty.entity.GeneratedLoanPenalty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GeneratedLoanPenaltyRepository extends JpaRepository<GeneratedLoanPenalty, Long> {

    List<GeneratedLoanPenalty> findByLoanIdOrderByPenaltyDateDesc(Long loanId);
}
