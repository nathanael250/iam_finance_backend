package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanRepayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByLoanNumber(String loanNumber);

    boolean existsByLoanNumber(String loanNumber);

    boolean existsByLoanAccount(String loanAccount);

    boolean existsByLoanNumberAndIdNot(String loanNumber, Long id);

    boolean existsByLoanAccountAndIdNot(String loanAccount, Long id);

    @Query("SELECT l FROM Loan l WHERE l.id = :id")
    Optional<Loan> findByIdWithLock(@Param("id") Long id);

    @Query("""
            SELECT l.id FROM Loan l
            WHERE l.status IN :statuses
            AND NOT EXISTS (
                SELECT 1 FROM LoanRepayment r WHERE r.loan = l
            )
            ORDER BY l.createdAt DESC
            """)
    List<Long> findLoanIdsWithNoRepayments(@Param("statuses") List<LoanStatus> statuses);

    @Query("""
            SELECT l.id FROM Loan l
            WHERE l.status IN :statuses
            AND l.maturityDate IS NOT NULL
            AND l.maturityDate < :today
            AND (
                COALESCE(l.loanBalance, 0) > 0
                OR COALESCE(l.principalBalance, 0) > 0
                OR EXISTS (
                    SELECT 1 FROM LoanRepaymentSchedule s
                    WHERE s.loan = l
                    AND s.status <> org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule$ScheduleStatus.PAID
                    AND COALESCE(s.totalPaid, 0) < COALESCE(s.totalDue, 0)
                )
            )
            ORDER BY l.maturityDate ASC
            """)
    List<Long> findLoanIdsPastMaturityDate(
            @Param("statuses") List<LoanStatus> statuses,
            @Param("today") LocalDate today
    );

    @Query("""
            SELECT DISTINCT l.id FROM Loan l
            JOIN LoanRepaymentSchedule s ON s.loan = l
            WHERE l.status IN :statuses
            AND s.status <> org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule$ScheduleStatus.PAID
            ORDER BY l.createdAt DESC
            """)
    List<Long> findLoanIdsWithPrincipalOutstanding(@Param("statuses") List<LoanStatus> statuses);

    @Query("""
            SELECT DISTINCT l FROM Loan l
            JOIN FETCH l.borrower borrower
            JOIN FETCH l.branch branch
            JOIN FETCH l.loanProduct product
            LEFT JOIN FETCH l.loanOfficer officer
            WHERE branch.id = :branchId
            AND (:loanProductId IS NULL OR product.id = :loanProductId)
            AND (:loanOfficerId IS NULL OR officer.id = :loanOfficerId)
            AND l.status = :status
            AND l.maturityDate IS NOT NULL
            AND l.maturityDate <= :maturityDate
            AND EXISTS (
                SELECT 1 FROM LoanRepaymentSchedule s
                WHERE s.loan = l
                AND (s.totalPaid IS NULL OR s.totalPaid < s.totalDue)
            )
            ORDER BY l.maturityDate ASC, borrower.lastName ASC, borrower.firstName ASC
            """)
    List<Loan> findPastMaturityCollectionLoans(
            @Param("branchId") Long branchId,
            @Param("loanProductId") Long loanProductId,
            @Param("loanOfficerId") Long loanOfficerId,
            @Param("maturityDate") LocalDate maturityDate,
            @Param("status") LoanStatus status
    );
}
