package org.example.iam_charity_backend.accounting.service;

import org.example.iam_charity_backend.accounting.dto.response.BalanceSheetAccountLineResponse;
import org.example.iam_charity_backend.accounting.dto.response.BalanceSheetAccountTypeResponse;
import org.example.iam_charity_backend.accounting.dto.response.BalanceSheetReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.BalanceSheetSectionResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowLineResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowMonthlyPeriodResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowMonthlyReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowSectionResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralJournalLineResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerAccountResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerEntryResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerSummaryAccountResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerSummaryResponse;
import org.example.iam_charity_backend.accounting.dto.response.ProfitLossAccountLineResponse;
import org.example.iam_charity_backend.accounting.dto.response.ProfitLossAccountTypeResponse;
import org.example.iam_charity_backend.accounting.dto.response.ProfitLossReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.ProfitLossSectionResponse;
import org.example.iam_charity_backend.accounting.dto.response.TrialBalanceAccountResponse;
import org.example.iam_charity_backend.accounting.dto.response.TrialBalanceReportResponse;
import org.example.iam_charity_backend.accounting.repository.BalanceSheetAccountProjection;
import org.example.iam_charity_backend.accounting.repository.CashBalanceProjection;
import org.example.iam_charity_backend.accounting.repository.CashFlowAccountProjection;
import org.example.iam_charity_backend.accounting.repository.CashFlowMonthlyAccountProjection;
import org.example.iam_charity_backend.accounting.repository.GeneralLedgerLineProjection;
import org.example.iam_charity_backend.accounting.repository.GeneralLedgerOpeningBalanceProjection;
import org.example.iam_charity_backend.accounting.repository.JournalEntryLineRepository;
import org.example.iam_charity_backend.accounting.repository.ProfitLossAccountProjection;
import org.example.iam_charity_backend.accounting.repository.TrialBalanceAccountProjection;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AccountingReportServiceImpl implements AccountingReportService {
    private static final String REVENUE = "Revenue";
    private static final String EXPENSES = "Expenses";
    private static final String ASSETS = "Assets";
    private static final String LIABILITIES = "Liabilities";
    private static final String EQUITY = "Equity";

    private final JournalEntryLineRepository journalEntryLineRepository;

    public AccountingReportServiceImpl(JournalEntryLineRepository journalEntryLineRepository) {
        this.journalEntryLineRepository = journalEntryLineRepository;
    }

    @Override
    public ProfitLossReportResponse getProfitLossReport(LocalDate fromDate, LocalDate toDate) {
        validateDateRange(fromDate, toDate);

        List<ProfitLossAccountProjection> rows = journalEntryLineRepository.findProfitLossAccounts(fromDate, toDate);
        ProfitLossSectionResponse revenueSection = buildSection(REVENUE, rows);
        ProfitLossSectionResponse expenseSection = buildSection(EXPENSES, rows);

        ProfitLossReportResponse response = new ProfitLossReportResponse();
        response.setFromDate(fromDate);
        response.setToDate(toDate);
        response.setTotalRevenue(revenueSection.getTotal());
        response.setTotalExpenses(expenseSection.getTotal());
        response.setNetProfitLoss(revenueSection.getTotal().subtract(expenseSection.getTotal()));
        response.setSections(List.of(revenueSection, expenseSection));
        return response;
    }

    @Override
    public TrialBalanceReportResponse getTrialBalanceReport(LocalDate fromDate, LocalDate toDate) {
        validateDateRange(fromDate, toDate);

        List<TrialBalanceAccountResponse> accounts = journalEntryLineRepository.findTrialBalanceAccounts(fromDate, toDate)
                .stream()
                .map(this::toTrialBalanceAccountResponse)
                .toList();

        BigDecimal totalDebit = accounts.stream()
                .map(TrialBalanceAccountResponse::getDebitTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = accounts.stream()
                .map(TrialBalanceAccountResponse::getCreditTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal difference = totalDebit.subtract(totalCredit);

        TrialBalanceReportResponse response = new TrialBalanceReportResponse();
        response.setFromDate(fromDate);
        response.setToDate(toDate);
        response.setTotalDebit(totalDebit);
        response.setTotalCredit(totalCredit);
        response.setDifference(difference);
        response.setBalanced(difference.compareTo(BigDecimal.ZERO) == 0);
        response.setAccounts(accounts);
        return response;
    }

    @Override
    public GeneralLedgerReportResponse getGeneralLedgerReport(
            LocalDate fromDate,
            LocalDate toDate,
            Long accountId,
            String accountGroup,
            Long accountTypeId
    ) {
        validateDateRange(fromDate, toDate);
        String normalizedAccountGroup = trimToNull(accountGroup);

        Map<Long, BigDecimal> openingBalances = new LinkedHashMap<>();
        for (GeneralLedgerOpeningBalanceProjection opening : journalEntryLineRepository.findGeneralLedgerOpeningBalances(
                fromDate,
                accountId,
                normalizedAccountGroup,
                accountTypeId
        )) {
            openingBalances.put(
                    opening.getAccountId(),
                    calculateSignedBalance(defaultZero(opening.getOpeningDebit()), defaultZero(opening.getOpeningCredit()))
            );
        }

        Map<Long, GeneralLedgerAccountBuilder> accountBuilders = new LinkedHashMap<>();
        for (GeneralLedgerLineProjection row : journalEntryLineRepository.findGeneralLedgerLines(
                fromDate,
                toDate,
                accountId,
                normalizedAccountGroup,
                accountTypeId
        )) {
            GeneralLedgerAccountBuilder builder = accountBuilders.computeIfAbsent(row.getAccountId(), key ->
                    new GeneralLedgerAccountBuilder(row, openingBalances.getOrDefault(row.getAccountId(), BigDecimal.ZERO))
            );
            builder.addEntry(row);
        }

        List<GeneralLedgerAccountResponse> accounts = accountBuilders.values().stream()
                .map(GeneralLedgerAccountBuilder::toResponse)
                .toList();

        BigDecimal totalDebit = accounts.stream()
                .map(GeneralLedgerAccountResponse::getTotalDebit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = accounts.stream()
                .map(GeneralLedgerAccountResponse::getTotalCredit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        GeneralLedgerReportResponse response = new GeneralLedgerReportResponse();
        response.setFromDate(fromDate);
        response.setToDate(toDate);
        response.setAccountId(accountId);
        response.setAccountGroup(normalizedAccountGroup);
        response.setAccountTypeId(accountTypeId);
        response.setTotalDebit(totalDebit);
        response.setTotalCredit(totalCredit);
        response.setAccounts(accounts);
        return response;
    }

    @Override
    public PageResponse<GeneralJournalLineResponse> getGeneralJournal(
            LocalDate fromDate,
            LocalDate toDate,
            Long accountId,
            String reference,
            String sortBy,
            String sortDirection,
            int page,
            int size
    ) {
        validateOptionalDateRange(fromDate, toDate);
        List<GeneralJournalLineResponse> rows = journalEntryLineRepository
                .findGeneralJournalLines(fromDate, toDate, accountId, trimToNull(reference))
                .stream()
                .map(this::toGeneralJournalLineResponse)
                .sorted(generalJournalComparator(sortBy, sortDirection))
                .toList();

        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        int fromIndex = Math.min(safePage * safeSize, rows.size());
        int toIndex = Math.min(fromIndex + safeSize, rows.size());
        List<GeneralJournalLineResponse> content = rows.subList(fromIndex, toIndex);
        int totalPages = rows.isEmpty() ? 0 : (int) Math.ceil((double) rows.size() / safeSize);

        return new PageResponse<>(
                content,
                safePage,
                safeSize,
                rows.size(),
                totalPages,
                safePage == 0,
                totalPages == 0 || safePage >= totalPages - 1,
                content.isEmpty()
        );
    }

    @Override
    public GeneralLedgerSummaryResponse getGeneralLedgerSummary(
            LocalDate fromDate,
            LocalDate toDate,
            String accountGroup,
            Long accountTypeId
    ) {
        GeneralLedgerReportResponse report = getGeneralLedgerReport(fromDate, toDate, null, accountGroup, accountTypeId);
        GeneralLedgerSummaryResponse response = new GeneralLedgerSummaryResponse();
        response.setFromDate(report.getFromDate());
        response.setToDate(report.getToDate());
        response.setTotalDebit(report.getTotalDebit());
        response.setTotalCredit(report.getTotalCredit());
        response.setAccounts(report.getAccounts().stream()
                .map(this::toGeneralLedgerSummaryAccountResponse)
                .toList());
        return response;
    }

    @Override
    public BalanceSheetReportResponse getBalanceSheetReport(LocalDate asOfDate) {
        if (asOfDate == null) throw new BadRequestException("As of date is required");

        List<BalanceSheetAccountProjection> rows = journalEntryLineRepository.findBalanceSheetAccounts(asOfDate);
        BalanceSheetSectionResponse assetsSection = buildBalanceSheetSection(ASSETS, rows);
        BalanceSheetSectionResponse liabilitiesSection = buildBalanceSheetSection(LIABILITIES, rows);
        BalanceSheetSectionResponse equitySection = buildBalanceSheetSection(EQUITY, rows);

        BigDecimal currentPeriodEarnings = calculateProfitLoss(null, asOfDate);
        appendCurrentEarnings(equitySection, currentPeriodEarnings);

        BigDecimal totalAssets = assetsSection.getTotal();
        BigDecimal totalLiabilities = liabilitiesSection.getTotal();
        BigDecimal totalEquity = equitySection.getTotal();
        BigDecimal totalLiabilitiesAndEquity = totalLiabilities.add(totalEquity);
        BigDecimal difference = totalAssets.subtract(totalLiabilitiesAndEquity);

        BalanceSheetReportResponse response = new BalanceSheetReportResponse();
        response.setAsOfDate(asOfDate);
        response.setTotalAssets(totalAssets);
        response.setTotalLiabilities(totalLiabilities);
        response.setTotalEquity(totalEquity);
        response.setCurrentPeriodEarnings(currentPeriodEarnings);
        response.setTotalLiabilitiesAndEquity(totalLiabilitiesAndEquity);
        response.setDifference(difference);
        response.setBalanced(difference.compareTo(BigDecimal.ZERO) == 0);
        response.setSections(List.of(assetsSection, liabilitiesSection, equitySection));
        return response;
    }

    @Override
    public CashFlowReportResponse getCashFlowReport(LocalDate fromDate, LocalDate toDate) {
        validateDateRange(fromDate, toDate);

        List<CashFlowSectionResponse> sections = buildCashFlowSections(
                journalEntryLineRepository.findCashFlowAccounts(fromDate, toDate)
        );
        BigDecimal totalReceipts = sections.stream()
                .map(CashFlowSectionResponse::getReceipts)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPayments = sections.stream()
                .map(CashFlowSectionResponse::getPayments)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netCashFlow = totalReceipts.subtract(totalPayments);
        BigDecimal previousBalance = calculateCashBalanceBefore(fromDate);

        CashFlowReportResponse response = new CashFlowReportResponse();
        response.setFromDate(fromDate);
        response.setToDate(toDate);
        response.setTotalReceipts(totalReceipts);
        response.setTotalPayments(totalPayments);
        response.setNetCashFlow(netCashFlow);
        response.setPreviousBalance(previousBalance);
        response.setClosingBalance(previousBalance.add(netCashFlow));
        response.setSections(sections);
        return response;
    }

    @Override
    public CashFlowMonthlyReportResponse getCashFlowMonthlyReport(LocalDate fromDate, LocalDate toDate) {
        validateDateRange(fromDate, toDate);

        Map<YearMonth, List<CashFlowMonthlyAccountProjection>> rowsByMonth = new LinkedHashMap<>();
        for (CashFlowMonthlyAccountProjection row : journalEntryLineRepository.findCashFlowMonthlyAccounts(fromDate, toDate)) {
            YearMonth yearMonth = YearMonth.of(row.getCashFlowYear(), row.getCashFlowMonth());
            rowsByMonth.computeIfAbsent(yearMonth, key -> new ArrayList<>()).add(row);
        }

        List<CashFlowMonthlyPeriodResponse> periods = new ArrayList<>();
        BigDecimal previousBalance = calculateCashBalanceBefore(fromDate);
        YearMonth currentMonth = YearMonth.from(fromDate);
        YearMonth endMonth = YearMonth.from(toDate);
        while (!currentMonth.isAfter(endMonth)) {
            List<CashFlowSectionResponse> sections = buildCashFlowSections(
                    toCashFlowAccountRows(rowsByMonth.getOrDefault(currentMonth, List.of()))
            );
            BigDecimal totalReceipts = sections.stream()
                    .map(CashFlowSectionResponse::getReceipts)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalPayments = sections.stream()
                    .map(CashFlowSectionResponse::getPayments)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal netCashFlow = totalReceipts.subtract(totalPayments);

            CashFlowMonthlyPeriodResponse period = new CashFlowMonthlyPeriodResponse();
            period.setYear(currentMonth.getYear());
            period.setMonth(currentMonth.getMonthValue());
            period.setPeriodStart(currentMonth.atDay(1).isBefore(fromDate) ? fromDate : currentMonth.atDay(1));
            period.setPeriodEnd(currentMonth.atEndOfMonth().isAfter(toDate) ? toDate : currentMonth.atEndOfMonth());
            period.setTotalReceipts(totalReceipts);
            period.setTotalPayments(totalPayments);
            period.setNetCashFlow(netCashFlow);
            period.setPreviousBalance(previousBalance);
            period.setClosingBalance(previousBalance.add(netCashFlow));
            period.setSections(sections);
            periods.add(period);

            previousBalance = period.getClosingBalance();
            currentMonth = currentMonth.plusMonths(1);
        }

        BigDecimal totalReceipts = periods.stream()
                .map(CashFlowMonthlyPeriodResponse::getTotalReceipts)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPayments = periods.stream()
                .map(CashFlowMonthlyPeriodResponse::getTotalPayments)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CashFlowMonthlyReportResponse response = new CashFlowMonthlyReportResponse();
        response.setFromDate(fromDate);
        response.setToDate(toDate);
        response.setTotalReceipts(totalReceipts);
        response.setTotalPayments(totalPayments);
        response.setNetCashFlow(totalReceipts.subtract(totalPayments));
        response.setPeriods(periods);
        return response;
    }

    private ProfitLossSectionResponse buildSection(String section, List<ProfitLossAccountProjection> rows) {
        Map<String, List<ProfitLossAccountProjection>> byType = new LinkedHashMap<>();
        for (ProfitLossAccountProjection row : rows) {
            if (section.equalsIgnoreCase(row.getAccountGroup())) {
                byType.computeIfAbsent(row.getAccountType(), key -> new ArrayList<>()).add(row);
            }
        }

        List<ProfitLossAccountTypeResponse> accountTypes = byType.entrySet().stream()
                .map(entry -> toAccountTypeResponse(entry.getKey(), entry.getValue()))
                .toList();

        BigDecimal total = accountTypes.stream()
                .map(ProfitLossAccountTypeResponse::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ProfitLossSectionResponse response = new ProfitLossSectionResponse();
        response.setSection(section);
        response.setTotal(total);
        response.setAccountTypes(accountTypes);
        return response;
    }

    private ProfitLossAccountTypeResponse toAccountTypeResponse(String accountType, List<ProfitLossAccountProjection> rows) {
        List<ProfitLossAccountLineResponse> accounts = rows.stream()
                .map(this::toAccountLineResponse)
                .toList();
        BigDecimal total = accounts.stream()
                .map(ProfitLossAccountLineResponse::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ProfitLossAccountTypeResponse response = new ProfitLossAccountTypeResponse();
        response.setAccountType(accountType);
        response.setTotal(total);
        response.setAccounts(accounts);
        return response;
    }

    private ProfitLossAccountLineResponse toAccountLineResponse(ProfitLossAccountProjection row) {
        ProfitLossAccountLineResponse response = new ProfitLossAccountLineResponse();
        response.setAccountId(row.getAccountId());
        response.setAccountCode(row.getAccountCode());
        response.setAccountName(row.getAccountName());
        response.setAmount(row.getAmount() == null ? BigDecimal.ZERO : row.getAmount());
        return response;
    }

    private BigDecimal calculateProfitLoss(LocalDate fromDate, LocalDate toDate) {
        List<ProfitLossAccountProjection> rows = journalEntryLineRepository.findProfitLossAccounts(fromDate, toDate);
        BigDecimal revenue = rows.stream()
                .filter(row -> REVENUE.equalsIgnoreCase(row.getAccountGroup()))
                .map(row -> defaultZero(row.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expenses = rows.stream()
                .filter(row -> EXPENSES.equalsIgnoreCase(row.getAccountGroup()))
                .map(row -> defaultZero(row.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return revenue.subtract(expenses);
    }

    private BalanceSheetSectionResponse buildBalanceSheetSection(String section, List<BalanceSheetAccountProjection> rows) {
        Map<String, List<BalanceSheetAccountProjection>> byType = new LinkedHashMap<>();
        for (BalanceSheetAccountProjection row : rows) {
            if (section.equalsIgnoreCase(row.getAccountGroup())) {
                byType.computeIfAbsent(row.getAccountType(), key -> new ArrayList<>()).add(row);
            }
        }

        List<BalanceSheetAccountTypeResponse> accountTypes = byType.entrySet().stream()
                .map(entry -> toBalanceSheetAccountTypeResponse(entry.getKey(), entry.getValue()))
                .toList();
        BigDecimal total = accountTypes.stream()
                .map(BalanceSheetAccountTypeResponse::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BalanceSheetSectionResponse response = new BalanceSheetSectionResponse();
        response.setSection(section);
        response.setTotal(total);
        response.setAccountTypes(new ArrayList<>(accountTypes));
        return response;
    }

    private BalanceSheetAccountTypeResponse toBalanceSheetAccountTypeResponse(String accountType, List<BalanceSheetAccountProjection> rows) {
        List<BalanceSheetAccountLineResponse> accounts = rows.stream()
                .map(this::toBalanceSheetAccountLineResponse)
                .toList();
        BigDecimal total = accounts.stream()
                .map(BalanceSheetAccountLineResponse::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BalanceSheetAccountTypeResponse response = new BalanceSheetAccountTypeResponse();
        response.setAccountType(accountType);
        response.setTotal(total);
        response.setAccounts(new ArrayList<>(accounts));
        return response;
    }

    private BalanceSheetAccountLineResponse toBalanceSheetAccountLineResponse(BalanceSheetAccountProjection row) {
        BalanceSheetAccountLineResponse response = new BalanceSheetAccountLineResponse();
        response.setAccountId(row.getAccountId());
        response.setAccountCode(row.getAccountCode());
        response.setAccountName(row.getAccountName());
        response.setAmount(calculateNormalBalance(row.getAccountGroup(), defaultZero(row.getDebitTotal()), defaultZero(row.getCreditTotal())));
        return response;
    }

    private void appendCurrentEarnings(BalanceSheetSectionResponse equitySection, BigDecimal currentPeriodEarnings) {
        BalanceSheetAccountLineResponse earningsLine = new BalanceSheetAccountLineResponse();
        earningsLine.setAccountName("Current Period Earnings");
        earningsLine.setAmount(currentPeriodEarnings);

        BalanceSheetAccountTypeResponse earningsType = new BalanceSheetAccountTypeResponse();
        earningsType.setAccountType("Current Earnings");
        earningsType.setTotal(currentPeriodEarnings);
        earningsType.setAccounts(List.of(earningsLine));

        List<BalanceSheetAccountTypeResponse> accountTypes = new ArrayList<>(equitySection.getAccountTypes());
        accountTypes.add(earningsType);
        equitySection.setAccountTypes(accountTypes);
        equitySection.setTotal(equitySection.getTotal().add(currentPeriodEarnings));
    }

    private List<CashFlowSectionResponse> buildCashFlowSections(List<CashFlowAccountProjection> rows) {
        Map<String, List<CashFlowAccountProjection>> byCashFlowType = new LinkedHashMap<>();
        for (CashFlowAccountProjection row : rows) {
            byCashFlowType.computeIfAbsent(row.getCashFlowType(), key -> new ArrayList<>()).add(row);
        }

        return byCashFlowType.entrySet().stream()
                .map(entry -> toCashFlowSectionResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    private List<CashFlowAccountProjection> toCashFlowAccountRows(List<CashFlowMonthlyAccountProjection> rows) {
        return rows.stream()
                .map(row -> new MonthlyCashFlowAccount(
                        row.getAccountId(),
                        row.getAccountCode(),
                        row.getAccountName(),
                        row.getCashFlowType(),
                        row.getAmount()
                ))
                .map(CashFlowAccountProjection.class::cast)
                .toList();
    }

    private CashFlowSectionResponse toCashFlowSectionResponse(String cashFlowType, List<CashFlowAccountProjection> rows) {
        List<CashFlowLineResponse> lines = rows.stream()
                .map(this::toCashFlowLineResponse)
                .toList();
        BigDecimal receipts = lines.stream()
                .map(CashFlowLineResponse::getAmount)
                .filter(amount -> amount.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal payments = lines.stream()
                .map(CashFlowLineResponse::getAmount)
                .filter(amount -> amount.compareTo(BigDecimal.ZERO) < 0)
                .map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CashFlowSectionResponse response = new CashFlowSectionResponse();
        response.setCashFlowType(cashFlowType);
        response.setReceipts(receipts);
        response.setPayments(payments);
        response.setNetCashFlow(receipts.subtract(payments));
        response.setLines(lines);
        return response;
    }

    private CashFlowLineResponse toCashFlowLineResponse(CashFlowAccountProjection row) {
        CashFlowLineResponse response = new CashFlowLineResponse();
        response.setAccountId(row.getAccountId());
        response.setAccountCode(row.getAccountCode());
        response.setAccountName(row.getAccountName());
        response.setAmount(defaultZero(row.getAmount()));
        return response;
    }

    private BigDecimal calculateCashBalanceBefore(LocalDate beforeDate) {
        CashBalanceProjection balance = journalEntryLineRepository.findCashBalanceBefore(beforeDate);
        if (balance == null) return BigDecimal.ZERO;
        return defaultZero(balance.getDebitTotal()).subtract(defaultZero(balance.getCreditTotal()));
    }

    private TrialBalanceAccountResponse toTrialBalanceAccountResponse(TrialBalanceAccountProjection row) {
        BigDecimal debitTotal = defaultZero(row.getDebitTotal());
        BigDecimal creditTotal = defaultZero(row.getCreditTotal());

        TrialBalanceAccountResponse response = new TrialBalanceAccountResponse();
        response.setAccountId(row.getAccountId());
        response.setAccountCode(row.getAccountCode());
        response.setAccountName(row.getAccountName());
        response.setAccountGroup(row.getAccountGroup());
        response.setAccountType(row.getAccountType());
        response.setDebitTotal(debitTotal);
        response.setCreditTotal(creditTotal);
        response.setBalance(calculateNormalBalance(row.getAccountGroup(), debitTotal, creditTotal));
        return response;
    }

    private GeneralJournalLineResponse toGeneralJournalLineResponse(GeneralLedgerLineProjection row) {
        GeneralJournalLineResponse response = new GeneralJournalLineResponse();
        response.setJournalEntryId(row.getJournalEntryId());
        response.setJournalEntryLineId(row.getJournalEntryLineId());
        response.setJournalDate(row.getJournalDate());
        response.setReference(row.getReference());
        response.setDescription(row.getDescription());
        response.setAccountId(row.getAccountId());
        response.setAccountCode(row.getAccountCode());
        response.setAccountName(row.getAccountName());
        response.setAccountGroup(row.getAccountGroup());
        response.setAccountTypeId(row.getAccountTypeId());
        response.setAccountType(row.getAccountType());
        response.setDebitAmount(defaultZero(row.getDebitAmount()));
        response.setCreditAmount(defaultZero(row.getCreditAmount()));
        return response;
    }

    private GeneralLedgerSummaryAccountResponse toGeneralLedgerSummaryAccountResponse(GeneralLedgerAccountResponse account) {
        GeneralLedgerSummaryAccountResponse response = new GeneralLedgerSummaryAccountResponse();
        response.setAccountId(account.getAccountId());
        response.setAccountCode(account.getAccountCode());
        response.setAccountName(account.getAccountName());
        response.setAccountGroup(account.getAccountGroup());
        response.setAccountTypeId(account.getAccountTypeId());
        response.setAccountType(account.getAccountType());
        response.setOpeningBalance(account.getOpeningBalance());
        response.setTotalDebit(account.getTotalDebit());
        response.setTotalCredit(account.getTotalCredit());
        response.setClosingBalance(account.getClosingBalance());
        return response;
    }

    private Comparator<GeneralJournalLineResponse> generalJournalComparator(String sortBy, String sortDirection) {
        Comparator<GeneralJournalLineResponse> comparator = switch (trimToNull(sortBy) == null ? "journalDate" : sortBy) {
            case "reference" -> Comparator.comparing(row -> row.getReference() == null ? "" : row.getReference());
            case "accountCode" -> Comparator.comparing(row -> row.getAccountCode() == null ? "" : row.getAccountCode());
            case "accountName" -> Comparator.comparing(row -> row.getAccountName() == null ? "" : row.getAccountName());
            case "debitAmount" -> Comparator.comparing(GeneralJournalLineResponse::getDebitAmount);
            case "creditAmount" -> Comparator.comparing(GeneralJournalLineResponse::getCreditAmount);
            default -> Comparator.comparing(GeneralJournalLineResponse::getJournalDate)
                    .thenComparing(GeneralJournalLineResponse::getJournalEntryId)
                    .thenComparing(GeneralJournalLineResponse::getJournalEntryLineId);
        };
        if ("asc".equalsIgnoreCase(sortDirection)) {
            return comparator;
        }
        return comparator.reversed();
    }

    private BigDecimal calculateNormalBalance(String accountGroup, BigDecimal debitTotal, BigDecimal creditTotal) {
        if (accountGroup != null) {
            String normalized = accountGroup.trim().toLowerCase();
            if (normalized.equals("liabilities") || normalized.equals("equity") || normalized.equals("revenue")) {
                return creditTotal.subtract(debitTotal);
            }
        }
        return debitTotal.subtract(creditTotal);
    }

    private BigDecimal calculateSignedBalance(BigDecimal debitTotal, BigDecimal creditTotal) {
        return debitTotal.subtract(creditTotal);
    }

    private void validateDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null) throw new BadRequestException("From date is required");
        if (toDate == null) throw new BadRequestException("To date is required");
        if (toDate.isBefore(fromDate)) throw new BadRequestException("To date cannot be before from date");
    }

    private void validateOptionalDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && toDate.isBefore(fromDate)) {
            throw new BadRequestException("To date cannot be before from date");
        }
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }

    private record MonthlyCashFlowAccount(
            Long accountId,
            String accountCode,
            String accountName,
            String cashFlowType,
            BigDecimal amount
    ) implements CashFlowAccountProjection {
        @Override
        public Long getAccountId() {
            return accountId;
        }

        @Override
        public String getAccountCode() {
            return accountCode;
        }

        @Override
        public String getAccountName() {
            return accountName;
        }

        @Override
        public String getCashFlowType() {
            return cashFlowType;
        }

        @Override
        public BigDecimal getAmount() {
            return amount;
        }
    }

    private class GeneralLedgerAccountBuilder {
        private final Long accountId;
        private final String accountCode;
        private final String accountName;
        private final String accountGroup;
        private final Long accountTypeId;
        private final String accountType;
        private final BigDecimal openingBalance;
        private BigDecimal totalDebit = BigDecimal.ZERO;
        private BigDecimal totalCredit = BigDecimal.ZERO;
        private BigDecimal runningBalance;
        private final List<GeneralLedgerEntryResponse> entries = new ArrayList<>();

        private GeneralLedgerAccountBuilder(GeneralLedgerLineProjection firstRow, BigDecimal openingBalance) {
            this.accountId = firstRow.getAccountId();
            this.accountCode = firstRow.getAccountCode();
            this.accountName = firstRow.getAccountName();
            this.accountGroup = firstRow.getAccountGroup();
            this.accountTypeId = firstRow.getAccountTypeId();
            this.accountType = firstRow.getAccountType();
            this.openingBalance = openingBalance;
            this.runningBalance = openingBalance;
        }

        private void addEntry(GeneralLedgerLineProjection row) {
            BigDecimal debitAmount = defaultZero(row.getDebitAmount());
            BigDecimal creditAmount = defaultZero(row.getCreditAmount());
            totalDebit = totalDebit.add(debitAmount);
            totalCredit = totalCredit.add(creditAmount);
            runningBalance = runningBalance.add(calculateSignedBalance(debitAmount, creditAmount));

            GeneralLedgerEntryResponse entry = new GeneralLedgerEntryResponse();
            entry.setJournalEntryId(row.getJournalEntryId());
            entry.setJournalEntryLineId(row.getJournalEntryLineId());
            entry.setJournalDate(row.getJournalDate());
            entry.setReference(row.getReference());
            entry.setDescription(row.getDescription());
            entry.setDebitAmount(debitAmount);
            entry.setCreditAmount(creditAmount);
            entry.setRunningBalance(runningBalance);
            entries.add(entry);
        }

        private GeneralLedgerAccountResponse toResponse() {
            GeneralLedgerAccountResponse response = new GeneralLedgerAccountResponse();
            response.setAccountId(accountId);
            response.setAccountCode(accountCode);
            response.setAccountName(accountName);
            response.setAccountGroup(accountGroup);
            response.setAccountTypeId(accountTypeId);
            response.setAccountType(accountType);
            response.setOpeningBalance(openingBalance);
            response.setTotalDebit(totalDebit);
            response.setTotalCredit(totalCredit);
            response.setClosingBalance(runningBalance);
            response.setEntries(entries);
            return response;
        }
    }
}
