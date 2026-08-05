package org.example.iam_charity_backend.expenses.repository;

import org.example.iam_charity_backend.expenses.entity.ExpenseFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseFileRepository extends JpaRepository<ExpenseFile, Long> {

    List<ExpenseFile> findByExpenseIdOrderByUploadedAtDesc(Long expenseId);
}
