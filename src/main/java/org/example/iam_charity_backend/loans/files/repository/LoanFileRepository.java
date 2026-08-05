package org.example.iam_charity_backend.loans.files.repository;

import org.example.iam_charity_backend.loans.files.entity.LoanFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanFileRepository extends JpaRepository<LoanFile, Long> {

    List<LoanFile> findByLoanIdAndDeletedFalseOrderByOriginalFileNameAsc(Long loanId);

    List<LoanFile> findByLoanIdAndFolderIdAndDeletedFalseOrderByOriginalFileNameAsc(Long loanId, Long folderId);

    long countByFolderIdAndDeletedFalse(Long folderId);
}
