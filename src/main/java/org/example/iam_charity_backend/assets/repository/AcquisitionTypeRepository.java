package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AcquisitionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AcquisitionTypeRepository extends JpaRepository<AcquisitionType, Long> {
    Optional<AcquisitionType> findByNameIgnoreCase(String name);
    List<AcquisitionType> findByActiveOrderByNameAsc(Boolean active);
}
