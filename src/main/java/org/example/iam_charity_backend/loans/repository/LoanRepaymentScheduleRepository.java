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
