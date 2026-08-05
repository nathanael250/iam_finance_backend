package org.example.iam_charity_backend.loans.files.repository;

import org.example.iam_charity_backend.loans.files.entity.LoanFileAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LoanFileAuditLogRepository extends JpaRepository<LoanFileAuditLog, Long> {

    @Query("""
            SELECT log FROM LoanFileAuditLog log
            WHERE log.loan.id = :loanId
            AND (:folderId IS NULL OR log.folderId = :folderId)
            AND (:fileId IS NULL OR log.fileId = :fileId)
            AND (:action IS NULL OR log.action = :action)
            ORDER BY log.performedAt DESC
            """)
    List<LoanFileAuditLog> findFiltered(
            @Param("loanId") Long loanId,
            @Param("folderId") Long folderId,
            @Param("fileId") Long fileId,
            @Param("action") String action
    );
}
