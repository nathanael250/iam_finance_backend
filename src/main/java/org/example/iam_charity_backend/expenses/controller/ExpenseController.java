package org.example.iam_charity_backend.expenses.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.expenses.dto.request.CreateExpenseRequest;
import org.example.iam_charity_backend.expenses.dto.request.RejectExpenseRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateExpenseRequest;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseResponse;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseSummaryResponse;
import org.example.iam_charity_backend.expenses.dto.response.FileResponse;
import org.example.iam_charity_backend.expenses.entity.Expense.ExpenseStatus;
import org.example.iam_charity_backend.expenses.service.ExpenseService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenses(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Long vendorId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) ExpenseStatus status,
            @RequestParam(required = false) Long loanId,
            @RequestParam(required = false) Long cashAccountId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Expenses retrieved successfully",
                expenseService.getExpenses(branchId, fromDate, toDate, vendorId, categoryId, status, loanId, cashAccountId)
        ));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ExpenseSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success("Expense summary retrieved successfully", expenseService.getSummary()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Expense retrieved successfully", expenseService.getExpenseById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseResponse>> createExpense(@RequestBody CreateExpenseRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Expense created successfully", expenseService.createExpense(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpense(
            @PathVariable Long id,
            @RequestBody UpdateExpenseRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Expense updated successfully", expenseService.updateExpense(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.ok(ApiResponse.success("Expense deleted successfully", null));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<ExpenseResponse>> submitExpense(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Expense submitted successfully", expenseService.submitExpense(id)));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<ExpenseResponse>> approveExpense(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Expense approved successfully", expenseService.approveExpense(id)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<ExpenseResponse>> rejectExpense(
            @PathVariable Long id,
            @RequestBody(required = false) RejectExpenseRequest request
    ) {
        String reason = request == null ? null : request.getReason();
        return ResponseEntity.ok(ApiResponse.success("Expense rejected successfully", expenseService.rejectExpense(id, reason)));
    }

    @PostMapping("/{id}/mark-paid")
    public ResponseEntity<ApiResponse<ExpenseResponse>> markExpensePaid(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Expense marked paid successfully", expenseService.markExpensePaid(id)));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<ExpenseResponse>> completeExpense(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Expense completed successfully", expenseService.completeExpense(id)));
    }

    @PostMapping("/{id}/files")
    public ResponseEntity<ApiResponse<FileResponse>> uploadFile(
            @PathVariable Long id,
            @RequestParam(required = false) Long uploadedById,
            @RequestParam MultipartFile file
    ) throws IOException {
        return ResponseEntity.ok(ApiResponse.success("Expense file uploaded successfully", expenseService.uploadFile(id, uploadedById, file)));
    }

    @GetMapping("/{id}/files")
    public ResponseEntity<ApiResponse<List<FileResponse>>> getFiles(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Expense files retrieved successfully", expenseService.getFiles(id)));
    }
}
