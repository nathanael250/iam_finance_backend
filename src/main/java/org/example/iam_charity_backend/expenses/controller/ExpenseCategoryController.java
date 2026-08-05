package org.example.iam_charity_backend.expenses.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.expenses.dto.request.CreateExpenseCategoryRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateExpenseCategoryRequest;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseCategoryResponse;
import org.example.iam_charity_backend.expenses.service.ExpenseCategoryService;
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

import java.util.List;

@RestController
@RequestMapping("/api/expense-categories")
public class ExpenseCategoryController {

    private final ExpenseCategoryService categoryService;

    public ExpenseCategoryController(ExpenseCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseCategoryResponse>>> getCategories(
            @RequestParam(required = false) Boolean active
    ) {
        return ResponseEntity.ok(ApiResponse.success("Expense categories retrieved successfully", categoryService.getCategories(active)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseCategoryResponse>> createCategory(@RequestBody CreateExpenseCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Expense category created successfully", categoryService.createCategory(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseCategoryResponse>> updateCategory(
            @PathVariable Long id,
            @RequestBody UpdateExpenseCategoryRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Expense category updated successfully", categoryService.updateCategory(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Expense category deleted successfully", null));
    }
}
