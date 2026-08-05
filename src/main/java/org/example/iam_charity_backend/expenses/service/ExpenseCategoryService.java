package org.example.iam_charity_backend.expenses.service;

import org.example.iam_charity_backend.expenses.dto.request.CreateExpenseCategoryRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateExpenseCategoryRequest;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseCategoryResponse;

import java.util.List;

public interface ExpenseCategoryService {
    List<ExpenseCategoryResponse> getCategories(Boolean active);
    ExpenseCategoryResponse createCategory(CreateExpenseCategoryRequest request);
    ExpenseCategoryResponse updateCategory(Long id, UpdateExpenseCategoryRequest request);
    void deleteCategory(Long id);
}
