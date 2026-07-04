package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.Collateral;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CollateralRepository extends JpaRepository<Collateral, Long> {

    List<Collateral> findByLoanIdOrderByCreatedAtDesc(Long loanId);

    Optional<Collateral> findByCollateralNumber(String collateralNumber);

    boolean existsByCollateralNumber(String collateralNumber);
}
