package org.example.iam_charity_backend.loans.files.repository;

import org.example.iam_charity_backend.loans.files.entity.LoanFileFolder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoanFileFolderRepository extends JpaRepository<LoanFileFolder, Long> {

    Optional<LoanFileFolder> findByLoanIdAndRootTrueAndActiveTrue(Long loanId);

    List<LoanFileFolder> findByLoanIdAndActiveTrueOrderByNameAsc(Long loanId);

    long countByParentFolderIdAndActiveTrue(Long parentFolderId);

    @Query("""
            SELECT COUNT(f) > 0 FROM LoanFileFolder f
            WHERE f.loan.id = :loanId
            AND f.active = true
            AND LOWER(f.name) = LOWER(:name)
            AND (
                (:parentFolderId IS NULL AND f.parentFolder IS NULL)
                OR (:parentFolderId IS NOT NULL AND f.parentFolder.id = :parentFolderId)
            )
            AND (:excludeFolderId IS NULL OR f.id <> :excludeFolderId)
            """)
    boolean existsDuplicateName(
            @Param("loanId") Long loanId,
            @Param("parentFolderId") Long parentFolderId,
            @Param("name") String name,
            @Param("excludeFolderId") Long excludeFolderId
    );
}
