package org.example.iam_charity_backend.expenses.repository;

import org.example.iam_charity_backend.expenses.entity.Expense;
import org.example.iam_charity_backend.expenses.entity.Expense.ExpenseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    boolean existsByExpenseNumber(String expenseNumber);

    boolean existsByVendorId(Long vendorId);

    boolean existsByCategoryId(Long categoryId);

    @Query("""
            SELECT e FROM Expense e
            JOIN FETCH e.category category
            JOIN FETCH e.cashAccount cashAccount
            JOIN FETCH e.branch branch
            LEFT JOIN FETCH e.vendor vendor
            LEFT JOIN FETCH e.loan loan
            LEFT JOIN FETCH e.createdBy creator
            WHERE (:branchId IS NULL OR branch.id = :branchId)
            AND (:fromDate IS NULL OR e.expenseDate >= :fromDate)
            AND (:toDate IS NULL OR e.expenseDate <= :toDate)
            AND (:vendorId IS NULL OR vendor.id = :vendorId)
            AND (:categoryId IS NULL OR category.id = :categoryId)
            AND (:status IS NULL OR e.status = :status)
            AND (:loanId IS NULL OR loan.id = :loanId)
            AND (:cashAccountId IS NULL OR cashAccount.id = :cashAccountId)
            ORDER BY e.expenseDate DESC, e.createdAt DESC
            """)
    List<Expense> findFiltered(
            @Param("branchId") Long branchId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("vendorId") Long vendorId,
            @Param("categoryId") Long categoryId,
            @Param("status") ExpenseStatus status,
            @Param("loanId") Long loanId,
            @Param("cashAccountId") Long cashAccountId
    );

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0) FROM Expense e
            """)
    BigDecimal sumAmount();

    @Query("""
            SELECT COALESCE(SUM(e.taxAmount), 0) FROM Expense e
            """)
    BigDecimal sumTaxAmount();

    long countByStatus(ExpenseStatus status);

    List<Expense> findByRecurringTrueAndNextRunDateLessThanEqual(LocalDate date);
}
