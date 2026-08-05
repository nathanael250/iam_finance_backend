package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepaymentScheduleRepository extends JpaRepository<LoanRepaymentSchedule, Long> {

    List<LoanRepaymentSchedule> findByLoanIdOrderByInstallmentNumberAsc(Long loanId);

    void deleteByLoanId(Long loanId);

    @Query("""
            SELECT s FROM LoanRepaymentSchedule s
            JOIN FETCH s.loan l
            JOIN FETCH l.borrower borrower
            JOIN FETCH l.branch branch
            JOIN FETCH l.loanProduct product
            LEFT JOIN FETCH l.loanOfficer officer
            WHERE branch.id = :branchId
            AND (:loanProductId IS NULL OR product.id = :loanProductId)
            AND (:loanOfficerId IS NULL OR officer.id = :loanOfficerId)
            AND l.status IN :loanStatuses
            AND s.dueDate BETWEEN :fromDate AND :toDate
            AND (s.totalPaid IS NULL OR s.totalPaid < s.totalDue)
            ORDER BY s.dueDate ASC, borrower.lastName ASC, borrower.firstName ASC, s.installmentNumber ASC
            """)
    List<LoanRepaymentSchedule> findDailyCollectionSchedules(
            @Param("branchId") Long branchId,
            @Param("loanProductId") Long loanProductId,
            @Param("loanOfficerId") Long loanOfficerId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("loanStatuses") List<org.example.iam_charity_backend.loans.entity.Loan.LoanStatus> loanStatuses
    );

    @Query("""
            SELECT s FROM LoanRepaymentSchedule s
            JOIN FETCH s.loan l
            JOIN FETCH l.borrower borrower
            JOIN FETCH l.branch branch
            JOIN FETCH l.loanProduct product
            LEFT JOIN FETCH l.loanOfficer officer
            WHERE branch.id = :branchId
            AND (:loanProductId IS NULL OR product.id = :loanProductId)
            AND (:loanOfficerId IS NULL OR officer.id = :loanOfficerId)
            AND l.status IN :loanStatuses
            AND s.dueDate < :missedUntilDate
            AND (s.totalPaid IS NULL OR s.totalPaid < s.totalDue)
            ORDER BY s.dueDate ASC, borrower.lastName ASC, borrower.firstName ASC, s.installmentNumber ASC
            """)
    List<LoanRepaymentSchedule> findMissedRepaymentSchedules(
            @Param("branchId") Long branchId,
            @Param("loanProductId") Long loanProductId,
            @Param("loanOfficerId") Long loanOfficerId,
            @Param("missedUntilDate") LocalDate missedUntilDate,
            @Param("loanStatuses") List<org.example.iam_charity_backend.loans.entity.Loan.LoanStatus> loanStatuses
    );

    @Query("""
            SELECT s FROM LoanRepaymentSchedule s
            JOIN FETCH s.loan l
            WHERE l.id IN :loanIds
            AND (s.totalPaid IS NULL OR s.totalPaid < s.totalDue)
            ORDER BY l.id ASC, s.installmentNumber ASC
            """)
    List<LoanRepaymentSchedule> findUnpaidSchedulesByLoanIds(@Param("loanIds") List<Long> loanIds);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loan.id = :loanId AND s.status IN :statuses ORDER BY s.dueDate ASC, s.installmentNumber ASC")
    List<LoanRepaymentSchedule> findByLoanIdAndStatusesWithLock(
            @Param("loanId") Long loanId,
            @Param("statuses") List<ScheduleStatus> statuses
    );

    @Query("""
            SELECT s FROM LoanRepaymentSchedule s
            JOIN FETCH s.loan l
            WHERE l.id = :loanId
            AND s.status = :status
            ORDER BY s.installmentNumber ASC
            """)
    List<LoanRepaymentSchedule> findByLoanIdAndStatus(
            @Param("loanId") Long loanId,
            @Param("status") ScheduleStatus status
    );

    @Query("""
            SELECT DISTINCT s.loan.id FROM LoanRepaymentSchedule s
            WHERE s.status IN :statuses
            """)
    List<Long> findLoanIdsByScheduleStatuses(@Param("statuses") List<ScheduleStatus> statuses);

    @Query("""
            SELECT DISTINCT s.loan.id FROM LoanRepaymentSchedule s
            WHERE s.status IN :statuses
            AND s.dueDate <= :date
            """)
    List<Long> findLoanIdsByScheduleStatusesAndDueDateBefore(
            @Param("statuses") List<ScheduleStatus> statuses,
            @Param("date") LocalDate date
    );

    @Query("""
            SELECT DISTINCT s.loan.id FROM LoanRepaymentSchedule s
            WHERE s.status IN :statuses
            AND s.dueDate BETWEEN :fromDate AND :toDate
            """)
    List<Long> findLoanIdsByScheduleStatusesAndDueDateBetween(
            @Param("statuses") List<ScheduleStatus> statuses,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}
