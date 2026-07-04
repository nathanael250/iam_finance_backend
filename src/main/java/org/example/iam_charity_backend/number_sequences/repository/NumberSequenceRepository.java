package org.example.iam_charity_backend.number_sequences.repository;

import org.example.iam_charity_backend.number_sequences.entity.NumberSequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NumberSequenceRepository extends JpaRepository<NumberSequence, Long> {

    Optional<NumberSequence> findBySequenceNameAndBranchId(String sequenceName, Long branchId);

    Optional<NumberSequence> findBySequenceNameAndBranchIsNull(String sequenceName);

    boolean existsBySequenceNameAndBranchId(String sequenceName, Long branchId);

    boolean existsBySequenceNameAndBranchIsNull(String sequenceName);

    boolean existsBySequenceNameAndBranchIdAndIdNot(String sequenceName, Long branchId, Long id);

    boolean existsBySequenceNameAndBranchIsNullAndIdNot(String sequenceName, Long id);

    @Query(value = """
            select * from number_sequences
            where sequence_name = :sequenceName
              and branch_id = :branchId
            for update
            """, nativeQuery = true)
    Optional<NumberSequence> lockBySequenceNameAndBranchId(
            @Param("sequenceName") String sequenceName,
            @Param("branchId") Long branchId
    );

    @Query(value = """
            select * from number_sequences
            where sequence_name = :sequenceName
              and branch_id is null
            for update
            """, nativeQuery = true)
    Optional<NumberSequence> lockBySequenceNameAndBranchIsNull(@Param("sequenceName") String sequenceName);
}
