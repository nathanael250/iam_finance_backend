package org.example.iam_charity_backend.chart_of_accounts.service;

import org.example.iam_charity_backend.account_groups.entity.AccountGroup;
import org.example.iam_charity_backend.account_groups.repository.AccountGroupRepository;
import org.example.iam_charity_backend.account_types.entity.AccountType;
import org.example.iam_charity_backend.account_types.repository.AccountTypeRepository;
import org.example.iam_charity_backend.cash_flow_types.entity.CashFlowType;
import org.example.iam_charity_backend.cash_flow_types.repository.CashFlowTypeRepository;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class ChartOfAccountSeeder implements CommandLineRunner {

    private static final String COMPANY = ChartOfAccount.DEFAULT_COMPANY_NAME;
    private static final String LEDGER = "View";

    private final ChartOfAccountRepository chartOfAccountRepository;
    private final AccountGroupRepository accountGroupRepository;
    private final AccountTypeRepository accountTypeRepository;
    private final CashFlowTypeRepository cashFlowTypeRepository;

    public ChartOfAccountSeeder(
            ChartOfAccountRepository chartOfAccountRepository,
            AccountGroupRepository accountGroupRepository,
            AccountTypeRepository accountTypeRepository,
            CashFlowTypeRepository cashFlowTypeRepository
    ) {
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.accountGroupRepository = accountGroupRepository;
        this.accountTypeRepository = accountTypeRepository;
        this.cashFlowTypeRepository = cashFlowTypeRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (DefaultAccount defaultAccount : defaultAccounts()) {
            if (!chartOfAccountRepository.existsByCompanyNameAndCode(COMPANY, defaultAccount.code())) {
                chartOfAccountRepository.save(toEntity(defaultAccount));
            }
        }
    }

    private ChartOfAccount toEntity(DefaultAccount defaultAccount) {

        ChartOfAccount account = new ChartOfAccount();

        account.setCompanyName(COMPANY);
        account.setCode(defaultAccount.code());
        account.setName(defaultAccount.name());
        AccountGroup accountGroup = findOrCreateAccountGroup(defaultAccount.group());
        account.setAccountGroup(accountGroup);
        account.setAccountType(findOrCreateAccountType(defaultAccount.type(), accountGroup));
        account.setCashFlowType(findOrCreateCashFlowType(defaultAccount.cashFlowType()));
        account.setBringForward(defaultAccount.bringForward());
        account.setLedger(LEDGER);
        account.setLocked(Boolean.TRUE);

        return account;
    }

    private AccountGroup findOrCreateAccountGroup(String name) {
        return accountGroupRepository.findByName(name)
                .orElseGet(() -> {
                    AccountGroup accountGroup = new AccountGroup();
                    accountGroup.setName(name);
                    return accountGroupRepository.save(accountGroup);
                });
    }

    private AccountType findOrCreateAccountType(String name, AccountGroup accountGroup) {
        return accountTypeRepository.findByName(name)
                .orElseGet(() -> {
                    AccountType accountType = new AccountType();
                    accountType.setName(name);
                    accountType.setGroup(accountGroup);
                    return accountTypeRepository.save(accountType);
                });
    }

    private CashFlowType findOrCreateCashFlowType(String name) {
        if (name == null) {
            return null;
        }
        return cashFlowTypeRepository.findByName(name)
                .orElseGet(() -> {
                    CashFlowType cashFlowType = new CashFlowType();
                    cashFlowType.setName(name);
                    return cashFlowTypeRepository.save(cashFlowType);
                });
    }

    private List<DefaultAccount> defaultAccounts() {
        return List.of(
                account("1010", "Cash", "Cash and Bank", "Assets", "Investing activities", true),
                account("1110", "Lender Investments", "Lender Investment", "Assets", "Investing activities", true),
                account("1190", "Inter-Branch Transfer", "Current Asset", "Assets", null, true),
                account("1210", "Gross Loans - Principal", "Loan", "Assets", "Operating activities", true),
                account("1310", "Receivable - Interest on Loans", "Receivable", "Assets", "Non Applicable", true),
                account("1320", "Receivable - Fee and Commission on Loans", "Receivable", "Assets", "Non Applicable", true),
                account("1330", "Receivable - Penalty on Loans", "Receivable", "Assets", "Non Applicable", true),
                account("1340", "Receivable - Revenue on Borrower Saving Deposits", "Receivable", "Assets", "Non Applicable", true),
                account("1350", "Receivable - Revenue on Investor Deposits", "Receivable", "Assets", "Non Applicable", true),
                account("1360", "Receivable - Non-operating Revenue", "Receivable", "Assets", "Non Applicable", true),
                account("1510", "Current Assets", "Current Asset", "Assets", "Investing activities", true),
                account("1610", "Non-current Asset", "Non-Current Asset", "Assets", "Investing activities", true),
                account("1611", "Accumulated Depreciation and Amortization", "Non-Current Asset", "Assets", "Investing activities", true),
                account("1710", "Deferred Capitalized Fee Income", "Contra-Asset", "Assets", "Operating activities", true),
                account("1810", "Borrower Term Deposits", "Borrower Saving Deposit", "Liabilities", null, true),
                account("1820", "Investor Term Deposits", "Investor Deposit", "Liabilities", null, true),
                account("2010", "Payable - On Borrower Saving Deposits", "Payable", "Liabilities", "Non Applicable", true),
                account("2020", "Payable - On Investor Deposits", "Payable", "Liabilities", "Non Applicable", true),
                account("2030", "Payable - On Merchant Borrowings", "Payable", "Liabilities", "Non Applicable", true),
                account("2040", "Payable - Payroll Expenses", "Payable", "Liabilities", "Non Applicable", true),
                account("2050", "Payable - Non-operating Expenses", "Payable", "Liabilities", "Non Applicable", true),
                account("2060", "Payable - Miscellaneous Expenses", "Payable", "Liabilities", "Non Applicable", true),
                account("2063", "Payable - Withholding Tax on Borrower Savings", "Payable", "Liabilities", null, true),
                account("2064", "Payable - Withholding Tax on Investor Deposits", "Payable", "Liabilities", null, true),
                account("2070", "Payable - Fee and Commission on Loans", "Payable", "Liabilities", "Operating activities", true),
                account("2110", "Current Liabilities", "Liability", "Liabilities", "Operating activities", true),
                account("2192", "Accounts Payable", "Accounts Payable", "Liabilities", "Non Applicable", true),
                account("2310", "Borrower Saving Deposits", "Borrower Saving Deposit", "Liabilities", "Operating activities", true),
                account("2410", "Investor Deposits", "Investor Deposit", "Liabilities", "Operating activities", true),
                account("2610", "Accumulated Loan Impairment", "Accumulated Loan Impairment", "Liabilities", "Non Applicable", true),
                account("2810", "Income Tax Liability", "Liability", "Liabilities", "Cash Flow from taxes", true),
                account("3010", "Branch Equity", "Equity", "Equity", "Financing activities", true),
                account("3110", "Retained Earnings (previous years)", "Retained Earning", "Equity", "Non Applicable", true),
                account("4010", "Interest on Loans", "Revenue from Loan", "Revenue", "Operating activities", false),
                account("4020", "Fee and Commission on Loans", "Revenue from Loan", "Revenue", "Operating activities", false),
                account("4030", "Penalty on Loans", "Revenue from Loan", "Revenue", "Operating activities", false),
                account("4050", "Revenue from Defaulted Loans - Principal", "Revenue from Loan", "Revenue", "Operating activities", false),
                account("4060", "Revenue from Restructured Loans", "Revenue from Loan", "Revenue", "Operating activities", false),
                account("4110", "Revenue from Capitalized Fees", "Revenue from Loan", "Revenue", "Operating activities", false),
                account("4210", "Revenue from Borrower Saving Deposits", "Revenue from Deposit", "Revenue", "Operating activities", false),
                account("4310", "Revenue from Investor Deposits", "Revenue from Deposit", "Revenue", "Operating activities", false),
                account("4510", "Non-operating Revenue", "Non-operating Revenue", "Revenue", "Non-operating activities", false),
                account("4520", "Gain on Asset Disposal", "Non-operating Revenue", "Revenue", "Operating activities", false),
                account("4610", "Subsidy", "Subsidy", "Revenue", "Financing activities", false),
                account("5110", "Provision for Impairment - Loan Principal", "Provision for Loan Impairment", "Expenses", "Non Applicable", false),
                account("5111", "Provision for Impairment - Interest on Loans", "Provision for Loan Impairment", "Expenses", "Non Applicable", false),
                account("5112", "Provision for Impairment - Fees and Commission on Loans", "Provision for Loan Impairment", "Expenses", "Non Applicable", false),
                account("5113", "Provision for Impairment - Penalty on Loans", "Provision for Loan Impairment", "Expenses", "Non Applicable", false),
                account("5120", "Default - Loan Principal", "Default Loan", "Expenses", "Non Applicable", false),
                account("5121", "Default - Interest on Loans", "Default Loan", "Expenses", "Non Applicable", false),
                account("5122", "Default - Fees and Commission on Loans", "Default Loan", "Expenses", "Non Applicable", false),
                account("5123", "Default - Penalty on Loans", "Default Loan", "Expenses", "Non Applicable", false),
                account("5130", "Depreciation and Amortization Expenses", "Depreciation", "Expenses", "Non Applicable", false),
                account("5140", "Restructured - Loan Principal", "Restructured Loan", "Expenses", "Non Applicable", false),
                account("5141", "Restructured - Interest on Loans", "Restructured Loan", "Expenses", "Non Applicable", false),
                account("5142", "Restructured - Fees and Commission on Loans", "Restructured Loan", "Expenses", "Non Applicable", false),
                account("5143", "Restructured - Penalty on Loans", "Restructured Loan", "Expenses", "Non Applicable", false),
                account("5150", "Loss on Asset Disposal", "Asset Disposal", "Expenses", "Operating activities", false),
                account("5210", "Payroll Expenses", "Miscellaneous Expense", "Expenses", "Operating activities", false),
                account("5220", "Rent Expense", "Operating Expense", "Expenses", "Operating activities", false),
                account("5221", "Utilities Expense", "Operating Expense", "Expenses", "Operating activities", false),
                account("5222", "Fuel & Transport Expense", "Operating Expense", "Expenses", "Operating activities", false),
                account("5223", "Office Supplies Expense", "Operating Expense", "Expenses", "Operating activities", false),
                account("5224", "Repairs & Maintenance Expense", "Operating Expense", "Expenses", "Operating activities", false),
                account("5225", "Communication & Internet Expense", "Operating Expense", "Expenses", "Operating activities", false),
                account("5226", "Marketing Expense", "Operating Expense", "Expenses", "Operating activities", false),
                account("5227", "Bank Charges", "Operating Expense", "Expenses", "Operating activities", false),
                account("5228", "Other Operating Expenses", "Operating Expense", "Expenses", "Operating activities", false),
                account("5230", "Exchange Rate Losses (Gains)", "Miscellaneous Expense", "Expenses", "Operating activities", false),
                account("5310", "Expenses on Borrower Saving Deposits", "Expenses on Deposit", "Expenses", "Operating activities", false),
                account("5410", "Expenses on Investor Deposits", "Expenses on Deposit", "Expenses", "Operating activities", false),
                account("5510", "Expense on Merchant Borrowings", "Expenses on Borrowing", "Expenses", "Financing activities", false),
                account("5610", "Non-operating Expenses", "Non-operating Expense", "Expenses", "Non-operating activities", false),
                account("5710", "Income Tax Expense", "Tax", "Expenses", "Cash Flow from taxes", false)
        );
    }

    private DefaultAccount account(
            String code,
            String name,
            String type,
            String group,
            String cashFlowType,
            boolean bringForward
    ) {
        return new DefaultAccount(code, name, type, group, cashFlowType, bringForward);
    }

    private record DefaultAccount(
            String code,
            String name,
            String type,
            String group,
            String cashFlowType,
            boolean bringForward
    ) {
    }
}
