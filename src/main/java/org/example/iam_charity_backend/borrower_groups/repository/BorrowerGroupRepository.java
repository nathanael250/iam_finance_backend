package org.example.iam_charity_backend.borrower_groups.repository;

import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BorrowerGroupRepository extends JpaRepository<BorrowerGroup, Long> {

    Optional<BorrowerGroup> findByGroupCode(String groupCode);

    boolean existsByGroupCode(String groupCode);

    boolean existsByGroupCodeAndIdNot(String groupCode, Long id);
}
