package org.example.iam_charity_backend.loans.penalty.repository;

import org.example.iam_charity_backend.loans.penalty.entity.LoanProductPenaltySetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanProductPenaltySettingRepository extends JpaRepository<LoanProductPenaltySetting, Long> {

    List<LoanProductPenaltySetting> findByLoanProductIdOrderByEffectiveFromDescCreatedAtDesc(Long loanProductId);
}
