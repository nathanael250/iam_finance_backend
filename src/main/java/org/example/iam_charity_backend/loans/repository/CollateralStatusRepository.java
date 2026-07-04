package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.CollateralStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CollateralStatusRepository extends JpaRepository<CollateralStatus, Long> {

    Optional<CollateralStatus> findByName(String name);

    boolean existsByName(String name);
}
