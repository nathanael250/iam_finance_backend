package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssetStatusRepository extends JpaRepository<AssetStatus, Long> {
    Optional<AssetStatus> findByNameIgnoreCase(String name);
    List<AssetStatus> findByActiveOrderByNameAsc(Boolean active);
}
