package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.LoanRepayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanRepaymentRepository extends JpaRepository<LoanRepayment, Long> {

    List<LoanRepayment> findByLoanIdOrderByPaymentDateDescCreatedAtDesc(Long loanId);

    Page<LoanRepayment> findByLoanId(Long loanId, Pageable pageable);

    Optional<LoanRepayment> findByReceiptNumber(String receiptNumber);

    boolean existsByReceiptNumber(String receiptNumber);

    boolean existsByReceiptNumberAndIdNot(String receiptNumber, Long id);

    List<LoanRepayment> findByScheduleIdOrderByPaymentDateDesc(Long scheduleId);

    @Query("""
            SELECT r FROM LoanRepayment r
            JOIN FETCH r.loan l
            JOIN FETCH l.borrower b
            LEFT JOIN FETCH r.receivedBy u
            WHERE (:loanId IS NULL OR l.id = :loanId)
            AND (:clientId IS NULL OR b.id = :clientId)
            AND (:paymentMethod IS NULL OR r.paymentMethod = :paymentMethod)
            AND (:startDate IS NULL OR r.paymentDate >= :startDate)
            AND (:endDate IS NULL OR r.paymentDate <= :endDate)
            AND (:search IS NULL OR :search = '' OR
                 l.loanNumber LIKE %:search% OR
                 l.loanAccount LIKE %:search% OR
                 CONCAT(b.firstName, ' ', b.lastName) LIKE %:search% OR
                 r.receiptNumber LIKE %:search%)
            ORDER BY r.paymentDate DESC, r.createdAt DESC
            """)
    Page<LoanRepayment> findRepaymentsWithFilters(
            @Param("loanId") Long loanId,
            @Param("clientId") Long clientId,
            @Param("paymentMethod") String paymentMethod,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("""
            SELECT COUNT(r) FROM LoanRepayment r
            JOIN r.loan l
            JOIN l.borrower b
            WHERE (:loanId IS NULL OR l.id = :loanId)
            AND (:clientId IS NULL OR b.id = :clientId)
            AND (:paymentMethod IS NULL OR r.paymentMethod = :paymentMethod)
            AND (:startDate IS NULL OR r.paymentDate >= :startDate)
            AND (:endDate IS NULL OR r.paymentDate <= :endDate)
            AND (:search IS NULL OR :search = '' OR
                 l.loanNumber LIKE %:search% OR
                 l.loanAccount LIKE %:search% OR
                 CONCAT(b.firstName, ' ', b.lastName) LIKE %:search% OR
                 r.receiptNumber LIKE %:search%)
            """)
    long countRepaymentsWithFilters(
            @Param("loanId") Long loanId,
            @Param("clientId") Long clientId,
            @Param("paymentMethod") String paymentMethod,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("search") String search
    );
}
