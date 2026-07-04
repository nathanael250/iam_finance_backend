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
}
