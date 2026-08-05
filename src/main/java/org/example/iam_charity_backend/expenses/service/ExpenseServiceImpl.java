package org.example.iam_charity_backend.expenses.service;

import org.example.iam_charity_backend.accounting.entity.JournalEntry;
import org.example.iam_charity_backend.accounting.service.AccountingPostingService;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.expenses.dto.request.CreateExpenseRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateExpenseRequest;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseResponse;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseSummaryResponse;
import org.example.iam_charity_backend.expenses.dto.response.FileResponse;
import org.example.iam_charity_backend.expenses.entity.Expense;
import org.example.iam_charity_backend.expenses.entity.Expense.ExpenseStatus;
import org.example.iam_charity_backend.expenses.entity.ExpenseCategory;
import org.example.iam_charity_backend.expenses.entity.ExpenseFile;
import org.example.iam_charity_backend.expenses.entity.Vendor;
import org.example.iam_charity_backend.expenses.mapper.ExpenseMapper;
import org.example.iam_charity_backend.expenses.repository.ExpenseCategoryRepository;
import org.example.iam_charity_backend.expenses.repository.ExpenseFileRepository;
import org.example.iam_charity_backend.expenses.repository.ExpenseRepository;
import org.example.iam_charity_backend.expenses.repository.VendorRepository;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseFileRepository expenseFileRepository;
    private final ExpenseCategoryRepository categoryRepository;
    private final VendorRepository vendorRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final LoanRepository loanRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final AccountingPostingService accountingPostingService;
    private final ExpenseMapper mapper;

    public ExpenseServiceImpl(
            ExpenseRepository expenseRepository,
            ExpenseFileRepository expenseFileRepository,
            ExpenseCategoryRepository categoryRepository,
            VendorRepository vendorRepository,
            ChartOfAccountRepository chartOfAccountRepository,
            LoanRepository loanRepository,
            BranchRepository branchRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService,
            AccountingPostingService accountingPostingService,
            ExpenseMapper mapper
    ) {
        this.expenseRepository = expenseRepository;
        this.expenseFileRepository = expenseFileRepository;
        this.categoryRepository = categoryRepository;
        this.vendorRepository = vendorRepository;
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.loanRepository = loanRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.accountingPostingService = accountingPostingService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses(Long branchId, LocalDate fromDate, LocalDate toDate, Long vendorId, Long categoryId, ExpenseStatus status, Long loanId, Long cashAccountId) {
        if (fromDate != null && toDate != null && toDate.isBefore(fromDate)) {
            throw new BadRequestException("Date to cannot be before date from");
        }
        return expenseRepository.findFiltered(branchId, fromDate, toDate, vendorId, categoryId, status, loanId, cashAccountId).stream()
                .map(mapper::toExpenseResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long id) {
        return mapper.toExpenseResponse(findExpense(id));
    }

    @Override
    @Transactional
    public ExpenseResponse createExpense(CreateExpenseRequest request) {
        validateCreate(request);
        Expense expense = new Expense();
        expense.setExpenseNumber(generateExpenseNumber());
        applyCreateFields(expense, request);
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(Long id, UpdateExpenseRequest request) {
        if (request == null) throw new BadRequestException("Expense request is required");
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.DRAFT, "Only draft expenses can be updated");
        applyUpdateFields(expense, request);
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public void deleteExpense(Long id) {
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.DRAFT, "Only draft expenses can be deleted");
        expenseRepository.delete(expense);
    }

    @Override
    @Transactional
    public ExpenseResponse submitExpense(Long id) {
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.DRAFT, "Only draft expenses can be submitted");
        expense.setStatus(ExpenseStatus.SUBMITTED);
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public ExpenseResponse approveExpense(Long id) {
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.SUBMITTED, "Only submitted expenses can be approved");
        expense.setStatus(ExpenseStatus.APPROVED);
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public ExpenseResponse rejectExpense(Long id, String reason) {
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.SUBMITTED, "Only submitted expenses can be rejected");
        expense.setStatus(ExpenseStatus.REJECTED);
        if (reason != null && !reason.isBlank()) {
            expense.setDescription(appendNote(expense.getDescription(), "Rejected: " + reason.trim()));
        }
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public ExpenseResponse markExpensePaid(Long id) {
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.APPROVED, "Only approved expenses can be marked paid");
        expense.setStatus(ExpenseStatus.PAID);
        Expense saved = expenseRepository.save(expense);
        if (saved.getAccountingJournalId() == null) {
            JournalEntry journalEntry = accountingPostingService.postExpensePayment(saved);
            saved.setAccountingJournalId(journalEntry.getId());
            saved = expenseRepository.save(saved);
        }
        return mapper.toExpenseResponse(saved);
    }

    @Override
    @Transactional
    public ExpenseResponse completeExpense(Long id) {
        Expense expense = findExpense(id);
        requireStatus(expense, ExpenseStatus.PAID, "Only paid expenses can be completed");
        expense.setStatus(ExpenseStatus.COMPLETED);
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseSummaryResponse getSummary() {
        ExpenseSummaryResponse summary = new ExpenseSummaryResponse();
        summary.setTotalExpenses(expenseRepository.count());
        summary.setTotalAmount(expenseRepository.sumAmount());
        summary.setTotalTaxes(expenseRepository.sumTaxAmount());
        summary.setPendingApprovals(expenseRepository.countByStatus(ExpenseStatus.SUBMITTED));
        summary.setApprovedExpenses(expenseRepository.countByStatus(ExpenseStatus.APPROVED));
        summary.setPaidExpenses(expenseRepository.countByStatus(ExpenseStatus.PAID));
        summary.setRejectedExpenses(expenseRepository.countByStatus(ExpenseStatus.REJECTED));
        return summary;
    }

    @Override
    @Transactional
    public FileResponse uploadFile(Long expenseId, Long uploadedById, MultipartFile file) throws IOException {
        Expense expense = findExpense(expenseId);
        User uploadedBy = uploadedById == null ? null : findUser(uploadedById);
        String filePath = fileStorageService.storeFile(file, "expenses/" + expenseId);

        ExpenseFile expenseFile = new ExpenseFile();
        expenseFile.setExpense(expense);
        expenseFile.setFileName(file.getOriginalFilename());
        expenseFile.setFilePath(filePath);
        expenseFile.setFileSize(file.getSize());
        expenseFile.setUploadedBy(uploadedBy);
        return mapper.toExpenseFileResponse(expenseFileRepository.save(expenseFile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileResponse> getFiles(Long expenseId) {
        findExpense(expenseId);
        return expenseFileRepository.findByExpenseIdOrderByUploadedAtDesc(expenseId).stream()
                .map(mapper::toExpenseFileResponse)
                .toList();
    }

    Expense findExpenseEntity(Long id) {
        return findExpense(id);
    }

    private void validateCreate(CreateExpenseRequest request) {
        if (request == null) throw new BadRequestException("Expense request is required");
        if (request.getExpenseDate() == null) throw new BadRequestException("Expense date is required");
        if (request.getCategoryId() == null) throw new BadRequestException("Expense category is required");
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be greater than zero");
        }
        if (request.getCashAccountId() == null) throw new BadRequestException("Cash account is required");
        if (request.getBranchId() == null) throw new BadRequestException("Branch is required");
        validateRecurring(request.getRecurring(), request.getRecurringFrequency(), request.getNextRunDate());
    }

    private void applyCreateFields(Expense expense, CreateExpenseRequest request) {
        expense.setExpenseDate(request.getExpenseDate());
        expense.setCategory(findCategory(request.getCategoryId()));
        expense.setAmount(request.getAmount());
        expense.setVendor(request.getVendorId() == null ? null : findVendor(request.getVendorId()));
        expense.setDescription(request.getDescription());
        expense.setCashAccount(findCashAccount(request.getCashAccountId()));
        expense.setTaxAmount(request.getTaxAmount() == null ? BigDecimal.ZERO : request.getTaxAmount());
        expense.setLoan(request.getLoanId() == null ? null : findLoan(request.getLoanId()));
        expense.setBranch(findBranch(request.getBranchId()));
        expense.setRecurring(Boolean.TRUE.equals(request.getRecurring()));
        expense.setRecurringFrequency(request.getRecurringFrequency());
        expense.setNextRunDate(request.getNextRunDate());
        expense.setCreatedBy(request.getCreatedById() == null ? null : findUser(request.getCreatedById()));
    }

    private void applyUpdateFields(Expense expense, UpdateExpenseRequest request) {
        if (request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be greater than zero");
        }
        Boolean recurring = request.getRecurring() == null ? expense.getRecurring() : request.getRecurring();
        validateRecurring(recurring, request.getRecurringFrequency() == null ? expense.getRecurringFrequency() : request.getRecurringFrequency(),
                request.getNextRunDate() == null ? expense.getNextRunDate() : request.getNextRunDate());

        if (request.getExpenseDate() != null) expense.setExpenseDate(request.getExpenseDate());
        if (request.getCategoryId() != null) expense.setCategory(findCategory(request.getCategoryId()));
        if (request.getAmount() != null) expense.setAmount(request.getAmount());
        if (request.getVendorId() != null) expense.setVendor(findVendor(request.getVendorId()));
        if (request.getDescription() != null) expense.setDescription(request.getDescription());
        if (request.getCashAccountId() != null) expense.setCashAccount(findCashAccount(request.getCashAccountId()));
        if (request.getTaxAmount() != null) expense.setTaxAmount(request.getTaxAmount());
        if (request.getLoanId() != null) expense.setLoan(findLoan(request.getLoanId()));
        if (request.getBranchId() != null) expense.setBranch(findBranch(request.getBranchId()));
        if (request.getRecurring() != null) expense.setRecurring(request.getRecurring());
        if (request.getRecurringFrequency() != null) expense.setRecurringFrequency(request.getRecurringFrequency());
        if (request.getNextRunDate() != null) expense.setNextRunDate(request.getNextRunDate());
    }

    private void validateRecurring(Boolean recurring, Expense.RecurringFrequency frequency, LocalDate nextRunDate) {
        if (Boolean.TRUE.equals(recurring)) {
            if (frequency == null) throw new BadRequestException("Recurring frequency is required for recurring expenses");
            if (nextRunDate == null) throw new BadRequestException("Next run date is required for recurring expenses");
        }
    }

    private Expense findExpense(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
    }

    private ExpenseCategory findCategory(Long id) {
        ExpenseCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense category not found"));
        if (Boolean.FALSE.equals(category.getActive())) {
            throw new BadRequestException("Expense category is inactive");
        }
        return category;
    }

    private Vendor findVendor(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
    }

    private ChartOfAccount findCashAccount(Long id) {
        return chartOfAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cash account not found"));
    }

    private Loan findLoan(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private Branch findBranch(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void requireStatus(Expense expense, ExpenseStatus requiredStatus, String message) {
        if (expense.getStatus() != requiredStatus) {
            throw new BadRequestException(message);
        }
    }

    private String generateExpenseNumber() {
        long next = expenseRepository.count() + 1;
        String expenseNumber;
        do {
            expenseNumber = "EXP-%06d".formatted(next++);
        } while (expenseRepository.existsByExpenseNumber(expenseNumber));
        return expenseNumber;
    }

    private String appendNote(String description, String note) {
        if (description == null || description.isBlank()) return note;
        return description + "\n" + note;
    }
}
