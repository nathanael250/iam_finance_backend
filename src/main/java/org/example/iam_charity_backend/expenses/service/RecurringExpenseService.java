package org.example.iam_charity_backend.expenses.service;

import org.example.iam_charity_backend.expenses.entity.Expense.RecurringFrequency;

import java.time.LocalDate;

public interface RecurringExpenseService {
    int generateRecurringExpenses();
    LocalDate calculateNextRunDate(LocalDate currentRunDate, RecurringFrequency frequency);
}
