package org.example.iam_charity_backend.accounting.service;

import org.example.iam_charity_backend.accounting.entity.JournalEntry;
import org.example.iam_charity_backend.accounting.entity.JournalEntryLine;
import org.example.iam_charity_backend.accounting.repository.JournalEntryRepository;
import org.example.iam_charity_backend.assets.entity.Asset;
import org.example.iam_charity_backend.assets.entity.AssetDisposal;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.expenses.entity.Expense;
import org.example.iam_charity_backend.loans.entity.LoanDisbursement;
import org.example.iam_charity_backend.loans.entity.LoanRepayment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AccountingPostingService {
    private static final String DEFAULT_COMPANY = ChartOfAccount.DEFAULT_COMPANY_NAME;
    private static final String GROSS_LOANS_PRINCIPAL_CODE = "1210";
    private static final String INTEREST_ON_LOANS_CODE = "4010";
    private static final String FEE_AND_COMMISSION_ON_LOANS_CODE = "4020";
    private static final String PENALTY_ON_LOANS_CODE = "4030";
    private static final String BRANCH_EQUITY_CODE = "3010";
    private static final String GAIN_ON_ASSET_DISPOSAL_CODE = "4520";
    private static final String LOSS_ON_ASSET_DISPOSAL_CODE = "5150";

    private final JournalEntryRepository journalEntryRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;

    public AccountingPostingService(
            JournalEntryRepository journalEntryRepository,
            ChartOfAccountRepository chartOfAccountRepository
    ) {
        this.journalEntryRepository = journalEntryRepository;
        this.chartOfAccountRepository = chartOfAccountRepository;
    }

    public JournalEntry postLoanDisbursement(LoanDisbursement disbursement, ChartOfAccount sourceAccount) {
        ChartOfAccount grossLoansPrincipal = findAccountByCode(GROSS_LOANS_PRINCIPAL_CODE);
        BigDecimal amount = disbursement.getAmount();

        JournalEntry entry = new JournalEntry();
        entry.setJournalDate(disbursement.getDisbursementDate().toLocalDate());
        entry.setReference("LOAN-DISBURSEMENT-" + disbursement.getId());
        entry.setDescription("Loan disbursement for loan " + disbursement.getLoan().getLoanNumber());
        entry.setCreatedBy(disbursement.getDisbursedBy());

        JournalEntryLine debitLine = new JournalEntryLine();
        debitLine.setAccount(grossLoansPrincipal);
        debitLine.setDebitAmount(amount);
        debitLine.setCreditAmount(BigDecimal.ZERO);
        debitLine.setDescription("Debit Gross Loans - Principal");
        entry.addLine(debitLine);

        JournalEntryLine creditLine = new JournalEntryLine();
        creditLine.setAccount(sourceAccount);
        creditLine.setDebitAmount(BigDecimal.ZERO);
        creditLine.setCreditAmount(amount);
        creditLine.setDescription("Credit source cash/bank account");
        entry.addLine(creditLine);

        return journalEntryRepository.save(entry);
    }

    public JournalEntry postLoanRepayment(LoanRepayment repayment, ChartOfAccount receivedAccount) {
        JournalEntry entry = new JournalEntry();
        entry.setJournalDate(repayment.getPaymentDate());
        entry.setReference("LOAN-REPAYMENT-" + repayment.getId());
        entry.setDescription("Loan repayment for loan " + repayment.getLoan().getLoanNumber());
        entry.setCreatedBy(repayment.getReceivedBy());

        BigDecimal totalCredit = BigDecimal.ZERO;
        totalCredit = addCreditLineIfPositive(entry, findAccountByCode(GROSS_LOANS_PRINCIPAL_CODE), repayment.getPrincipalPaid(), "Credit Gross Loans - Principal");
        totalCredit = totalCredit.add(addCreditLineIfPositive(entry, findAccountByCode(INTEREST_ON_LOANS_CODE), repayment.getInterestPaid(), "Credit Interest on Loans"));
        totalCredit = totalCredit.add(addCreditLineIfPositive(entry, findAccountByCode(FEE_AND_COMMISSION_ON_LOANS_CODE), repayment.getFeesPaid(), "Credit Fee and Commission on Loans"));
        totalCredit = totalCredit.add(addCreditLineIfPositive(entry, findAccountByCode(PENALTY_ON_LOANS_CODE), repayment.getPenaltyPaid(), "Credit Penalty on Loans"));

        JournalEntryLine debitLine = new JournalEntryLine();
        debitLine.setAccount(receivedAccount);
        debitLine.setDebitAmount(totalCredit);
        debitLine.setCreditAmount(BigDecimal.ZERO);
        debitLine.setDescription("Debit received cash/bank account");
        entry.addLine(debitLine);

        return journalEntryRepository.save(entry);
    }

    public JournalEntry postExpensePayment(Expense expense) {
        ChartOfAccount expenseAccount = expense.getCategory().getExpenseAccount();
        if (expenseAccount == null) {
            throw new ResourceNotFoundException("Expense category is not mapped to a chart of account");
        }

        JournalEntry entry = new JournalEntry();
        entry.setJournalDate(expense.getExpenseDate());
        entry.setReference("EXPENSE-" + expense.getId());
        entry.setDescription("Expense payment " + expense.getExpenseNumber());
        entry.setCreatedBy(expense.getCreatedBy());

        JournalEntryLine debitLine = new JournalEntryLine();
        debitLine.setAccount(expenseAccount);
        debitLine.setDebitAmount(expense.getAmount());
        debitLine.setCreditAmount(BigDecimal.ZERO);
        debitLine.setDescription("Debit " + expenseAccount.getName());
        entry.addLine(debitLine);

        JournalEntryLine creditLine = new JournalEntryLine();
        creditLine.setAccount(expense.getCashAccount());
        creditLine.setDebitAmount(BigDecimal.ZERO);
        creditLine.setCreditAmount(expense.getAmount());
        creditLine.setDescription("Credit paid cash/bank account");
        entry.addLine(creditLine);

        return journalEntryRepository.save(entry);
    }

    public JournalEntry postAssetAcquisition(Asset asset) {
        if (!Boolean.TRUE.equals(asset.getCapitalized())) {
            return null;
        }

        ChartOfAccount assetAccount = asset.getAssetCategory().getAssetAccount();
        ChartOfAccount creditAccount = isOpeningBalance(asset)
                ? findAccountByCode(BRANCH_EQUITY_CODE)
                : asset.getOffsetAccount();

        if (creditAccount == null) {
            throw new ResourceNotFoundException("Offset account is required for purchased assets");
        }

        BigDecimal amount = asset.getAcquisitionValue();
        JournalEntry entry = new JournalEntry();
        entry.setJournalDate(asset.getAcquisitionDate());
        entry.setReference("ASSET-ACQUISITION-" + asset.getId());
        entry.setDescription("Asset acquisition " + asset.getAssetNumber());
        entry.setCreatedBy(asset.getCreatedBy());

        JournalEntryLine debitLine = new JournalEntryLine();
        debitLine.setAccount(assetAccount);
        debitLine.setDebitAmount(amount);
        debitLine.setCreditAmount(BigDecimal.ZERO);
        debitLine.setDescription("Debit " + assetAccount.getName());
        entry.addLine(debitLine);

        JournalEntryLine creditLine = new JournalEntryLine();
        creditLine.setAccount(creditAccount);
        creditLine.setDebitAmount(BigDecimal.ZERO);
        creditLine.setCreditAmount(amount);
        creditLine.setDescription(isOpeningBalance(asset) ? "Credit Branch Equity" : "Credit offset cash/bank account");
        entry.addLine(creditLine);

        return journalEntryRepository.save(entry);
    }

    public JournalEntry postAssetDisposal(AssetDisposal disposal) {
        Asset asset = disposal.getAsset();
        ChartOfAccount assetAccount = asset.getAssetCategory().getAssetAccount();
        ChartOfAccount accumulatedDepreciationAccount = asset.getAssetCategory().getAccumulatedDepreciationAccount();

        if (disposal.getSaleAmount() != null
                && disposal.getSaleAmount().compareTo(BigDecimal.ZERO) > 0
                && disposal.getProceedsAccount() == null) {
            throw new ResourceNotFoundException("Proceeds account is required when disposal sale amount is greater than zero");
        }
        if (disposal.getAccumulatedDepreciation() != null
                && disposal.getAccumulatedDepreciation().compareTo(BigDecimal.ZERO) > 0
                && accumulatedDepreciationAccount == null) {
            throw new ResourceNotFoundException("Asset category is not mapped to an accumulated depreciation account");
        }

        JournalEntry entry = new JournalEntry();
        entry.setJournalDate(disposal.getDisposalDate());
        entry.setReference("ASSET-DISPOSAL-" + disposal.getId());
        entry.setDescription("Asset disposal " + asset.getAssetNumber());

        addDebitLineIfPositive(entry, disposal.getProceedsAccount(), disposal.getSaleAmount(), "Debit disposal proceeds account");
        addDebitLineIfPositive(entry, accumulatedDepreciationAccount, disposal.getAccumulatedDepreciation(), "Debit accumulated depreciation");
        addDebitLineIfPositive(entry, findAccountByCode(LOSS_ON_ASSET_DISPOSAL_CODE), disposal.getLossAmount(), "Debit Loss on Asset Disposal");

        addCreditLineIfPositive(entry, assetAccount, disposal.getGrossAssetCost(), "Credit fixed asset cost");
        addCreditLineIfPositive(entry, findAccountByCode(GAIN_ON_ASSET_DISPOSAL_CODE), disposal.getGainAmount(), "Credit Gain on Asset Disposal");

        return journalEntryRepository.save(entry);
    }

    private BigDecimal addDebitLineIfPositive(JournalEntry entry, ChartOfAccount account, BigDecimal amount, String description) {
        BigDecimal safeAmount = amount == null ? BigDecimal.ZERO : amount;
        if (safeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (account == null) {
            throw new ResourceNotFoundException("Debit account is required for " + description);
        }
        JournalEntryLine line = new JournalEntryLine();
        line.setAccount(account);
        line.setDebitAmount(safeAmount);
        line.setCreditAmount(BigDecimal.ZERO);
        line.setDescription(description);
        entry.addLine(line);
        return safeAmount;
    }

    private BigDecimal addCreditLineIfPositive(JournalEntry entry, ChartOfAccount account, BigDecimal amount, String description) {
        BigDecimal safeAmount = amount == null ? BigDecimal.ZERO : amount;
        if (safeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (account == null) {
            throw new ResourceNotFoundException("Credit account is required for " + description);
        }
        JournalEntryLine line = new JournalEntryLine();
        line.setAccount(account);
        line.setDebitAmount(BigDecimal.ZERO);
        line.setCreditAmount(safeAmount);
        line.setDescription(description);
        entry.addLine(line);
        return safeAmount;
    }

    private ChartOfAccount findAccountByCode(String code) {
        return chartOfAccountRepository.findByCompanyNameAndCode(DEFAULT_COMPANY, code)
                .orElseThrow(() -> new ResourceNotFoundException("Chart of account not found for code " + code));
    }

    private boolean isOpeningBalance(Asset asset) {
        return asset.getAcquisitionType() != null
                && asset.getAcquisitionType().getName() != null
                && asset.getAcquisitionType().getName().equalsIgnoreCase("Opening Balance");
    }
}
