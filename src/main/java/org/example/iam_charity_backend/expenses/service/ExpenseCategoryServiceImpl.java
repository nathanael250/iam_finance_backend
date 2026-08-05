package org.example.iam_charity_backend.expenses.service;

import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.expenses.dto.request.CreateExpenseCategoryRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateExpenseCategoryRequest;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseCategoryResponse;
import org.example.iam_charity_backend.expenses.entity.ExpenseCategory;
import org.example.iam_charity_backend.expenses.entity.ExpenseCategory.ExpenseType;
import org.example.iam_charity_backend.expenses.mapper.ExpenseMapper;
import org.example.iam_charity_backend.expenses.repository.ExpenseCategoryRepository;
import org.example.iam_charity_backend.expenses.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExpenseCategoryServiceImpl implements ExpenseCategoryService {

    private final ExpenseCategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final ExpenseMapper mapper;

    public ExpenseCategoryServiceImpl(
            ExpenseCategoryRepository categoryRepository,
            ExpenseRepository expenseRepository,
            ChartOfAccountRepository chartOfAccountRepository,
            ExpenseMapper mapper
    ) {
        this.categoryRepository = categoryRepository;
        this.expenseRepository = expenseRepository;
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseCategoryResponse> getCategories(Boolean active) {
        return categoryRepository.findAll().stream()
                .filter(category -> active == null || active.equals(category.getActive()))
                .map(mapper::toCategoryResponse)
                .toList();
    }

    @Override
    @Transactional
    public ExpenseCategoryResponse createCategory(CreateExpenseCategoryRequest request) {
        if (request == null) throw new BadRequestException("Expense category request is required");
        if (!hasText(request.getName())) throw new BadRequestException("Category name is required");
        if (categoryRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new BadRequestException("Expense category already exists");
        }
        ExpenseCategory category = new ExpenseCategory();
        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        ExpenseType expenseType = request.getExpenseType() == null ? ExpenseType.OPERATING : request.getExpenseType();
        category.setExpenseType(expenseType);
        if (request.getExpenseAccountId() != null) {
            category.setExpenseAccount(findExpenseAccount(request.getExpenseAccountId(), expenseType));
        }
        return mapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public ExpenseCategoryResponse updateCategory(Long id, UpdateExpenseCategoryRequest request) {
        if (request == null) throw new BadRequestException("Expense category request is required");
        ExpenseCategory category = findCategory(id);
        if (request.getName() != null) {
            if (!hasText(request.getName())) throw new BadRequestException("Category name cannot be empty");
            if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.getName().trim(), id)) {
                throw new BadRequestException("Expense category already exists");
            }
            category.setName(request.getName().trim());
        }
        if (request.getDescription() != null) category.setDescription(request.getDescription());
        ExpenseType expenseType = request.getExpenseType() == null ? category.getExpenseType() : request.getExpenseType();
        if (request.getExpenseType() != null) {
            category.setExpenseType(expenseType);
        }
        if (request.getExpenseAccountId() != null) {
            category.setExpenseAccount(findExpenseAccount(request.getExpenseAccountId(), expenseType));
        } else if (request.getExpenseType() != null && category.getExpenseAccount() != null) {
            validateExpenseAccountType(category.getExpenseAccount(), expenseType);
        }
        if (request.getActive() != null) category.setActive(request.getActive());
        return mapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        ExpenseCategory category = findCategory(id);
        if (expenseRepository.existsByCategoryId(id)) {
            category.setActive(false);
            categoryRepository.save(category);
        } else {
            categoryRepository.delete(category);
        }
    }

    private ExpenseCategory findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense category not found"));
    }

    private ChartOfAccount findExpenseAccount(Long id, ExpenseType expenseType) {
        ChartOfAccount account = chartOfAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense account not found"));
        if (account.getAccountGroup() == null || !"Expenses".equalsIgnoreCase(account.getAccountGroup().getName())) {
            throw new BadRequestException("Expense category account must belong to the Expenses account group");
        }
        validateExpenseAccountType(account, expenseType);
        return account;
    }

    private void validateExpenseAccountType(ChartOfAccount account, ExpenseType expenseType) {
        boolean nonOperatingAccount = isNonOperatingExpenseAccount(account);
        if (expenseType == ExpenseType.NON_OPERATING && !nonOperatingAccount) {
            throw new BadRequestException("Non-operating expense categories must use a non-operating expense account");
        }
        if (expenseType == ExpenseType.OPERATING && nonOperatingAccount) {
            throw new BadRequestException("Operating expense categories cannot use a non-operating expense account");
        }
    }

    private boolean isNonOperatingExpenseAccount(ChartOfAccount account) {
        if ("5610".equals(account.getCode())) {
            return true;
        }
        if (account.getAccountType() != null && account.getAccountType().getName() != null
                && account.getAccountType().getName().equalsIgnoreCase("Non-operating Expense")) {
            return true;
        }
        return account.getName() != null && account.getName().equalsIgnoreCase("Non-operating Expenses");
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
