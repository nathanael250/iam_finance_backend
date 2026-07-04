package org.example.iam_charity_backend.cash_flow_types.repository;

import org.example.iam_charity_backend.cash_flow_types.entity.CashFlowType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CashFlowTypeRepository extends JpaRepository<CashFlowType, Long> {
    Optional<CashFlowType> findByName(String name);
    boolean existsByName(String name);
}
