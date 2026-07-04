package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.CollateralType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CollateralTypeRepository extends JpaRepository<CollateralType, Long> {

    Optional<CollateralType> findByName(String name);

    boolean existsByName(String name);
}
