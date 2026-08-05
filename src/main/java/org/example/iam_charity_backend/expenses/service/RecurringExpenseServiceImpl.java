package org.example.iam_charity_backend.expenses.service;

import org.example.iam_charity_backend.expenses.entity.Expense;
import org.example.iam_charity_backend.expenses.entity.Expense.RecurringFrequency;
import org.example.iam_charity_backend.expenses.repository.ExpenseRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RecurringExpenseServiceImpl implements RecurringExpenseService {

    private final ExpenseRepository expenseRepository;

    public RecurringExpenseServiceImpl(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    public int generateRecurringExpenses() {
        LocalDate today = LocalDate.now();
        List<Expense> dueExpenses = expenseRepository.findByRecurringTrueAndNextRunDateLessThanEqual(today);
        int generated = 0;
        for (Expense template : dueExpenses) {
            if (template.getRecurringFrequency() == null || template.getNextRunDate() == null) {
                continue;
            }

            Expense generatedExpense = new Expense();
            generatedExpense.setExpenseNumber(generateExpenseNumber());
            generatedExpense.setExpenseDate(template.getNextRunDate());
            generatedExpense.setCategory(template.getCategory());
            generatedExpense.setAmount(template.getAmount());
            generatedExpense.setVendor(template.getVendor());
            generatedExpense.setDescription(template.getDescription());
            generatedExpense.setCashAccount(template.getCashAccount());
            generatedExpense.setTaxAmount(template.getTaxAmount());
            generatedExpense.setLoan(template.getLoan());
            generatedExpense.setBranch(template.getBranch());
            generatedExpense.setRecurring(false);
            generatedExpense.setCreatedBy(template.getCreatedBy());
            expenseRepository.save(generatedExpense);

            template.setNextRunDate(calculateNextRunDate(template.getNextRunDate(), template.getRecurringFrequency()));
            expenseRepository.save(template);
            generated++;
        }
        return generated;
    }

    @Override
    public LocalDate calculateNextRunDate(LocalDate currentRunDate, RecurringFrequency frequency) {
        return switch (frequency) {
            case DAILY -> currentRunDate.plusDays(1);
            case WEEKLY -> currentRunDate.plusWeeks(1);
            case MONTHLY -> currentRunDate.plusMonths(1);
            case QUARTERLY -> currentRunDate.plusMonths(3);
            case YEARLY -> currentRunDate.plusYears(1);
        };
    }

    private String generateExpenseNumber() {
        long next = expenseRepository.count() + 1;
        String expenseNumber;
        do {
            expenseNumber = "EXP-%06d".formatted(next++);
        } while (expenseRepository.existsByExpenseNumber(expenseNumber));
        return expenseNumber;
    }
}
