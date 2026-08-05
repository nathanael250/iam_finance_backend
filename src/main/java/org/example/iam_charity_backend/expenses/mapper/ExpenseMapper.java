package org.example.iam_charity_backend.expenses.mapper;

import org.example.iam_charity_backend.expenses.dto.response.ExpenseCategoryResponse;
import org.example.iam_charity_backend.expenses.dto.response.ExpenseResponse;
import org.example.iam_charity_backend.expenses.dto.response.FileResponse;
import org.example.iam_charity_backend.expenses.dto.response.VendorResponse;
import org.example.iam_charity_backend.expenses.entity.Expense;
import org.example.iam_charity_backend.expenses.entity.ExpenseCategory;
import org.example.iam_charity_backend.expenses.entity.ExpenseFile;
import org.example.iam_charity_backend.expenses.entity.Vendor;
import org.example.iam_charity_backend.expenses.entity.VendorFile;
import org.springframework.stereotype.Component;

@Component
public class ExpenseMapper {

    public VendorResponse toVendorResponse(Vendor vendor) {
        VendorResponse response = new VendorResponse();
        response.setId(vendor.getId());
        response.setVendorNumber(vendor.getVendorNumber());
        response.setCompanyName(vendor.getCompanyName());
        response.setFirstName(vendor.getFirstName());
        response.setLastName(vendor.getLastName());
        response.setPhoneNumber(vendor.getPhoneNumber());
        response.setEmail(vendor.getEmail());
        response.setCountry(vendor.getCountry());
        response.setTaxIdentificationNumber(vendor.getTaxIdentificationNumber());
        response.setAddress(vendor.getAddress());
        response.setCity(vendor.getCity());
        response.setProvince(vendor.getProvince());
        response.setPaymentTerms(vendor.getPaymentTerms());
        response.setNotes(vendor.getNotes());
        response.setStatus(vendor.getStatus());
        response.setCreatedAt(vendor.getCreatedAt());
        response.setUpdatedAt(vendor.getUpdatedAt());
        return response;
    }

    public ExpenseCategoryResponse toCategoryResponse(ExpenseCategory category) {
        ExpenseCategoryResponse response = new ExpenseCategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setExpenseType(category.getExpenseType());
        if (category.getExpenseAccount() != null) {
            response.setExpenseAccountId(category.getExpenseAccount().getId());
            response.setExpenseAccountCode(category.getExpenseAccount().getCode());
            response.setExpenseAccountName(category.getExpenseAccount().getName());
        }
        response.setActive(category.getActive());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());
        return response;
    }

    public ExpenseResponse toExpenseResponse(Expense expense) {
        ExpenseResponse response = new ExpenseResponse();
        response.setId(expense.getId());
        response.setExpenseNumber(expense.getExpenseNumber());
        response.setExpenseDate(expense.getExpenseDate());
        response.setCategoryId(expense.getCategory().getId());
        response.setCategoryName(expense.getCategory().getName());
        response.setAmount(expense.getAmount());
        if (expense.getVendor() != null) {
            response.setVendorId(expense.getVendor().getId());
            response.setVendorName(vendorName(expense.getVendor()));
        }
        response.setDescription(expense.getDescription());
        response.setCashAccountId(expense.getCashAccount().getId());
        response.setCashAccountName(expense.getCashAccount().getName());
        response.setTaxAmount(expense.getTaxAmount());
        if (expense.getLoan() != null) {
            response.setLoanId(expense.getLoan().getId());
            response.setLoanNumber(expense.getLoan().getLoanNumber());
        }
        response.setBranchId(expense.getBranch().getId());
        response.setBranchName(expense.getBranch().getName());
        response.setRecurring(expense.getRecurring());
        response.setRecurringFrequency(expense.getRecurringFrequency());
        response.setNextRunDate(expense.getNextRunDate());
        response.setStatus(expense.getStatus());
        if (expense.getCreatedBy() != null) {
            response.setCreatedById(expense.getCreatedBy().getId());
            response.setCreatedByName(expense.getCreatedBy().getName());
        }
        response.setAccountingJournalId(expense.getAccountingJournalId());
        response.setCreatedAt(expense.getCreatedAt());
        response.setUpdatedAt(expense.getUpdatedAt());
        return response;
    }

    public FileResponse toVendorFileResponse(VendorFile file) {
        FileResponse response = new FileResponse();
        response.setId(file.getId());
        response.setFileName(file.getFileName());
        response.setFilePath(file.getFilePath());
        response.setFileSize(file.getFileSize());
        if (file.getUploadedBy() != null) {
            response.setUploadedById(file.getUploadedBy().getId());
            response.setUploadedByName(file.getUploadedBy().getName());
        }
        response.setUploadedAt(file.getUploadedAt());
        return response;
    }

    public FileResponse toExpenseFileResponse(ExpenseFile file) {
        FileResponse response = new FileResponse();
        response.setId(file.getId());
        response.setFileName(file.getFileName());
        response.setFilePath(file.getFilePath());
        response.setFileSize(file.getFileSize());
        if (file.getUploadedBy() != null) {
            response.setUploadedById(file.getUploadedBy().getId());
            response.setUploadedByName(file.getUploadedBy().getName());
        }
        response.setUploadedAt(file.getUploadedAt());
        return response;
    }

    public String vendorName(Vendor vendor) {
        if (vendor.getCompanyName() != null && !vendor.getCompanyName().isBlank()) {
            return vendor.getCompanyName();
        }
        return ((vendor.getFirstName() == null ? "" : vendor.getFirstName()) + " "
                + (vendor.getLastName() == null ? "" : vendor.getLastName())).trim();
    }
}
