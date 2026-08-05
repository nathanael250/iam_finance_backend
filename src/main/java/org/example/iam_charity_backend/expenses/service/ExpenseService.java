package org.example.iam_charity_backend.expenses.service;

import org.example.iam_charity_backend.expenses.dto.request.CreateExpenseRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateExpenseRequest;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseResponse;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseSummaryResponse;
import org.example.iam_charity_backend.expenses.dto.response.FileResponse;
import org.example.iam_charity_backend.expenses.entity.Expense.ExpenseStatus;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseService {
    List<ExpenseResponse> getExpenses(Long branchId, LocalDate fromDate, LocalDate toDate, Long vendorId, Long categoryId, ExpenseStatus status, Long loanId, Long cashAccountId);
    ExpenseResponse getExpenseById(Long id);
    ExpenseResponse createExpense(CreateExpenseRequest request);
    ExpenseResponse updateExpense(Long id, UpdateExpenseRequest request);
    void deleteExpense(Long id);
    ExpenseResponse submitExpense(Long id);
    ExpenseResponse approveExpense(Long id);
    ExpenseResponse rejectExpense(Long id, String reason);
    ExpenseResponse markExpensePaid(Long id);
    ExpenseResponse completeExpense(Long id);
    ExpenseSummaryResponse getSummary();
    FileResponse uploadFile(Long expenseId, Long uploadedById, MultipartFile file) throws IOException;
    List<FileResponse> getFiles(Long expenseId);
}
