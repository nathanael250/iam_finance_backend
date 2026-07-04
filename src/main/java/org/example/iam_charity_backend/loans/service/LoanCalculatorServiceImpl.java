package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.loan_products.repository.LoanProductRepository;
import org.example.iam_charity_backend.loans.dto.request.EffectiveRatesRequest;
import org.example.iam_charity_backend.loans.dto.request.LoanCalculatorRequest;
import org.example.iam_charity_backend.loans.dto.request.PaymentScheduleRequest;
import org.example.iam_charity_backend.loans.dto.request.QuickCalculateRequest;
import org.example.iam_charity_backend.loans.dto.request.ScenarioCompareRequest;
import org.example.iam_charity_backend.loans.dto.request.ScenarioCompareRequest.ScenarioItem;
import org.example.iam_charity_backend.loans.dto.response.CalculationPreset;
import org.example.iam_charity_backend.loans.dto.response.EffectiveRatesResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanCalculatorResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanCalculatorResponse.CalculationResults;
import org.example.iam_charity_backend.loans.dto.response.LoanCalculatorResponse.InputParameters;
import org.example.iam_charity_backend.loans.dto.response.LoanCalculatorResponse.InstallmentRow;
import org.example.iam_charity_backend.loans.dto.response.PaymentScheduleResponse;
import org.example.iam_charity_backend.loans.dto.response.PaymentScheduleResponse.PaymentScheduleRow;
import org.example.iam_charity_backend.loans.dto.response.PaymentScheduleResponse.ScheduleSummary;
import org.example.iam_charity_backend.loans.dto.response.ScenarioCompareResponse;
import org.example.iam_charity_backend.loans.dto.response.ScenarioCompareResponse.ComparisonSummary;
import org.example.iam_charity_backend.loans.dto.response.ScenarioCompareResponse.ScenarioCalculationResults;
import org.example.iam_charity_backend.loans.dto.response.ScenarioCompareResponse.ScenarioResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class LoanCalculatorServiceImpl implements LoanCalculatorService {

    private static final MathContext MC = new MathContext(16, RoundingMode.HALF_UP);
    private static final int SCALE = 2;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final LoanProductRepository loanProductRepository;

    public LoanCalculatorServiceImpl(LoanProductRepository loanProductRepository) {
        this.loanProductRepository = loanProductRepository;
    }

    @Override
    public LoanCalculatorResponse calculate(LoanCalculatorRequest request) {
        normalizeRequest(request);
        validateRequest(request);

        BigDecimal principal = request.getPrincipalAmount();
        BigDecimal primaryRate = resolvePrimaryRate(request);
        String primaryRatePeriod = request.getPrimaryRatePeriod();
        BigDecimal primaryDuration = resolvePrimaryDuration(request);
        String primaryDurationUnit = request.getPrimaryDurationUnit();
        String interestMethod = request.getInterestMethod();
        String interestType = request.getInterestType() != null ? request.getInterestType() : "fixed";
        String repaymentCycle = request.getRepaymentCycle();
        int numberOfRepayments = request.getNumberOfRepayments() != null
                ? request.getNumberOfRepayments()
                : convertDurationToRepayments(primaryDuration, primaryDurationUnit, repaymentCycle);

        LocalDate releaseDate = request.getLoanReleaseDate() != null
                ? LocalDate.parse(request.getLoanReleaseDate(), FMT)
                : LocalDate.now();

        LocalDate firstPaymentDate = calculateFirstPaymentDate(releaseDate, repaymentCycle);
        List<LocalDate> dueDates = generateDueDates(firstPaymentDate, repaymentCycle, numberOfRepayments);

        BigDecimal totalInterest;
        BigDecimal totalAmount;
        BigDecimal installmentAmount;
        BigDecimal effectiveAnnualRate;
        List<InstallmentRow> installments;

        BigDecimal periodRate = convertRateToPeriodicRate(primaryRate, primaryRatePeriod, repaymentCycle);

        switch (normalizeInterestMethod(interestMethod)) {
            case "flat" -> {
                BigDecimal totalInterestRate = calculateFlatTotalInterestRate(primaryRate, primaryRatePeriod, primaryDuration);
                totalInterest = principal.multiply(totalInterestRate);
                totalAmount = principal.add(totalInterest);
                installmentAmount = totalAmount.divide(BigDecimal.valueOf(numberOfRepayments), 10, RoundingMode.HALF_UP);
                BigDecimal principalPer = principal.divide(BigDecimal.valueOf(numberOfRepayments), 10, RoundingMode.HALF_UP);
                BigDecimal interestPer = totalInterest.divide(BigDecimal.valueOf(numberOfRepayments), 10, RoundingMode.HALF_UP);
                effectiveAnnualRate = calculateEffectiveAnnualRate(totalInterestRate, primaryDuration);
                installments = buildNodeSchedule(principal, installmentAmount, totalInterest, numberOfRepayments, dueDates,
                        "flat", principalPer, interestPer, periodRate);
            }
            case "reducing_balance" -> {
                installmentAmount = calculateReducingBalanceEMI(principal, periodRate, numberOfRepayments);
                totalAmount = installmentAmount.multiply(BigDecimal.valueOf(numberOfRepayments));
                totalInterest = totalAmount.subtract(principal);
                effectiveAnnualRate = calculateEffectiveAnnualRateFromPeriodic(periodRate, repaymentCycle);
                installments = buildNodeSchedule(principal, installmentAmount, totalInterest, numberOfRepayments, dueDates,
                        "reducing_balance", null, null, periodRate);
            }
            case "simple" -> {
                BigDecimal annualRate = convertRateToAnnual(primaryRate, primaryRatePeriod);
                BigDecimal durationInYears = primaryDuration.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
                totalInterest = principal.multiply(annualRate).multiply(durationInYears);
                totalAmount = principal.add(totalInterest);
                installmentAmount = totalAmount.divide(BigDecimal.valueOf(numberOfRepayments), 10, RoundingMode.HALF_UP);
                effectiveAnnualRate = annualRate;
                installments = buildNodeSchedule(principal, installmentAmount, totalInterest, numberOfRepayments, dueDates,
                        "simple", null, null, periodRate);
            }
            case "compound" -> {
                BigDecimal annualRate = convertRateToAnnual(primaryRate, primaryRatePeriod);
                BigDecimal durationInYears = primaryDuration.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
                totalAmount = principal.multiply(BigDecimal.valueOf(Math.pow(BigDecimal.ONE.add(annualRate).doubleValue(), durationInYears.doubleValue())));
                totalInterest = totalAmount.subtract(principal);
                installmentAmount = totalAmount.divide(BigDecimal.valueOf(numberOfRepayments), 10, RoundingMode.HALF_UP);
                effectiveAnnualRate = annualRate;
                installments = buildNodeSchedule(principal, installmentAmount, totalInterest, numberOfRepayments, dueDates,
                        "compound", null, null, periodRate);
            }
            default -> {
                throw new BadRequestException("Invalid interest method");
            }
        }

        if (installmentAmount == null && !installments.isEmpty()) {
            installmentAmount = installments.get(0).getInstallmentAmount();
        }

        String maturityDate = dueDates.isEmpty() ? null : dueDates.get(dueDates.size() - 1).toString();

        CalculationResults results = new CalculationResults();
        results.setPrincipalAmount(principal);
        results.setTotalInterest(totalInterest.setScale(SCALE, RoundingMode.HALF_UP));
        results.setTotalAmount(totalAmount.setScale(SCALE, RoundingMode.HALF_UP));
        results.setInstallmentAmount(installmentAmount != null ? installmentAmount.setScale(SCALE, RoundingMode.HALF_UP) : null);
        results.setEffectiveAnnualRate(effectiveAnnualRate.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros());
        results.setFirstPaymentDate(firstPaymentDate.toString());
        results.setNumberOfRepayments(numberOfRepayments);
        results.setCalculationMethodUsed(interestMethod + "_" + primaryRatePeriod);
        results.setMaturityDate(maturityDate);
        results.setInstallments(installments);

        InputParameters inputParams = buildInputParameters(request);

        LoanCalculatorResponse response = new LoanCalculatorResponse();
        response.setCalculationId("CALC_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        response.setInputParameters(inputParams);
        response.setCalculationResults(results);
        response.setCalculatedAt(java.time.Instant.now().toString());
        return response;
    }

    @Override
    public LoanCalculatorResponse quickCalculate(QuickCalculateRequest request) {
        if (request.getPresetName() == null || request.getPresetName().isBlank())
            throw new BadRequestException("Preset name is required");
        if (request.getPrincipalAmount() == null || request.getPrincipalAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new BadRequestException("Principal amount must be greater than 0");

        CalculationPreset preset = getCalculationPresets().stream()
                .filter(p -> p.getName().equals(request.getPresetName()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Preset not found: " + request.getPresetName()));

        LoanCalculatorRequest calcReq = new LoanCalculatorRequest();
        calcReq.setPrincipalAmount(request.getPrincipalAmount());
        calcReq.setLoanReleaseDate(LocalDate.now().toString());
        calcReq.setInterestMethod(preset.getInterestMethod());
        calcReq.setInterestType("fixed");

        BigDecimal rate = request.getCustomRate() != null ? request.getCustomRate() : resolvePresetRate(preset);
        calcReq.setPrimaryRatePeriod(preset.getPrimaryRatePeriod());
        setPrimaryRate(calcReq, rate, preset.getPrimaryRatePeriod());

        calcReq.setPrimaryDuration(BigDecimal.valueOf(preset.getLoanDurationMonths() != null ? preset.getLoanDurationMonths() : preset.getLoanDurationWeeks() != null ? preset.getLoanDurationWeeks() : preset.getLoanDurationDays()));
        calcReq.setPrimaryDurationUnit(preset.getPrimaryDurationUnit());
        calcReq.setRepaymentCycle(preset.getRepaymentCycle());
        calcReq.setNumberOfRepayments(preset.getNumberOfRepayments());

        return calculate(calcReq);
    }

    @Override
    public ScenarioCompareResponse compareScenarios(ScenarioCompareRequest request) {
        if (request.getScenarios() == null || request.getScenarios().size() < 2)
            throw new BadRequestException("At least 2 scenarios are required for comparison");
        if (request.getScenarios().size() > 5)
            throw new BadRequestException("Maximum 5 scenarios can be compared at once");

        List<ScenarioResult> results = new ArrayList<>();
        for (int i = 0; i < request.getScenarios().size(); i++) {
            ScenarioItem item = request.getScenarios().get(i);
            ScenarioResult sr = new ScenarioResult();
            sr.setScenarioName(item.getScenarioName() != null ? item.getScenarioName() : "Scenario " + (i + 1));

            try {
                LoanCalculatorRequest calcReq = new LoanCalculatorRequest();
                calcReq.setPrincipalAmount(item.getPrincipalAmount());
                calcReq.setLoanReleaseDate(item.getLoanReleaseDate() != null ? item.getLoanReleaseDate() : LocalDate.now().toString());
                calcReq.setInterestMethod(item.getInterestMethod());
                calcReq.setInterestType(item.getInterestType() != null ? item.getInterestType() : "fixed");
                calcReq.setPrimaryInterestRate(item.getPrimaryInterestRate());
                calcReq.setPrimaryRatePeriod(item.getPrimaryRatePeriod());
                calcReq.setPrimaryDuration(item.getPrimaryDuration());
                calcReq.setPrimaryDurationUnit(item.getPrimaryDurationUnit());
                calcReq.setRepaymentCycle(item.getRepaymentCycle());
                calcReq.setNumberOfRepayments(item.getNumberOfRepayments());

                LoanCalculatorResponse calcResp = calculate(calcReq);

                ScenarioCalculationResults scr = new ScenarioCalculationResults();
                scr.setTotalAmount(calcResp.getCalculationResults().getTotalAmount());
                scr.setTotalInterest(calcResp.getCalculationResults().getTotalInterest());
                scr.setInstallmentAmount(calcResp.getCalculationResults().getInstallmentAmount());
                scr.setEffectiveAnnualRate(calcResp.getCalculationResults().getEffectiveAnnualRate());
                scr.setMaturityDate(calcResp.getCalculationResults().getMaturityDate());
                sr.setResults(scr);

                ScenarioCompareResponse.InputParams ip = new ScenarioCompareResponse.InputParams();
                ip.setPrincipalAmount(item.getPrincipalAmount());
                ip.setLoanReleaseDate(item.getLoanReleaseDate());
                ip.setInterestMethod(item.getInterestMethod());
                ip.setInterestType(item.getInterestType());
                ip.setPrimaryInterestRate(item.getPrimaryInterestRate());
                ip.setPrimaryRatePeriod(item.getPrimaryRatePeriod());
                ip.setPrimaryDuration(item.getPrimaryDuration());
                ip.setPrimaryDurationUnit(item.getPrimaryDurationUnit());
                ip.setRepaymentCycle(item.getRepaymentCycle());
                ip.setNumberOfRepayments(item.getNumberOfRepayments());
                sr.setInputParameters(ip);
            } catch (Exception e) {
                sr.setError("Calculation failed: " + e.getMessage());
            }
            results.add(sr);
        }

        ComparisonSummary summary = null;
        List<ScenarioResult> valid = results.stream().filter(r -> r.getError() == null && r.getResults() != null).toList();
        if (valid.size() >= 2) {
            summary = new ComparisonSummary();

            ScenarioCompareResponse.BestWorst bestTotal = new ScenarioCompareResponse.BestWorst();
            ScenarioCompareResponse.BestWorst worstTotal = new ScenarioCompareResponse.BestWorst();
            ScenarioCompareResponse.BestWorst lowInst = new ScenarioCompareResponse.BestWorst();
            ScenarioCompareResponse.BestWorst highInst = new ScenarioCompareResponse.BestWorst();

            BigDecimal minTotal = valid.stream().map(r -> r.getResults().getTotalAmount()).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
            BigDecimal maxTotal = valid.stream().map(r -> r.getResults().getTotalAmount()).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
            BigDecimal minInst = valid.stream().map(r -> r.getResults().getInstallmentAmount()).filter(java.util.Objects::nonNull).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
            BigDecimal maxInst = valid.stream().map(r -> r.getResults().getInstallmentAmount()).filter(java.util.Objects::nonNull).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
            BigDecimal minInt = valid.stream().map(r -> r.getResults().getTotalInterest()).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
            BigDecimal maxInt = valid.stream().map(r -> r.getResults().getTotalInterest()).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

            valid.stream().filter(r -> r.getResults().getTotalAmount().compareTo(minTotal) == 0).findFirst().ifPresent(r -> { bestTotal.setScenario(r.getScenarioName()); bestTotal.setAmount(minTotal); });
            valid.stream().filter(r -> r.getResults().getTotalAmount().compareTo(maxTotal) == 0).findFirst().ifPresent(r -> { worstTotal.setScenario(r.getScenarioName()); worstTotal.setAmount(maxTotal); });
            valid.stream().filter(r -> r.getResults().getInstallmentAmount() != null && r.getResults().getInstallmentAmount().compareTo(minInst) == 0).findFirst().ifPresent(r -> { lowInst.setScenario(r.getScenarioName()); lowInst.setAmount(minInst); });
            valid.stream().filter(r -> r.getResults().getInstallmentAmount() != null && r.getResults().getInstallmentAmount().compareTo(maxInst) == 0).findFirst().ifPresent(r -> { highInst.setScenario(r.getScenarioName()); highInst.setAmount(maxInst); });

            summary.setBestTotalAmount(bestTotal);
            summary.setWorstTotalAmount(worstTotal);
            summary.setLowestInstallment(lowInst);
            summary.setHighestInstallment(highInst);

            ScenarioCompareResponse.TotalInterestRange tir = new ScenarioCompareResponse.TotalInterestRange();
            tir.setMin(minInt);
            tir.setMax(maxInt);
            tir.setDifference(maxInt.subtract(minInt));
            summary.setTotalInterestRange(tir);
        }

        ScenarioCompareResponse response = new ScenarioCompareResponse();
        response.setScenarios(results);
        response.setComparisonSummary(summary);
        response.setComparedAt(java.time.Instant.now().toString());
        return response;
    }

    @Override
    public List<CalculationPreset> getCalculationPresets() {
        List<CalculationPreset> presets = new ArrayList<>();

        CalculationPreset p1 = new CalculationPreset();
        p1.setName("Personal Loan - 6 Months (Monthly)");
        p1.setDescription("Standard personal loan with monthly payments");
        p1.setInterestMethod("reducing_balance");
        p1.setInterestType("fixed");
        p1.setInterestRatePerMonth(new BigDecimal("0.03"));
        p1.setPrimaryRatePeriod("monthly");
        p1.setLoanDurationMonths(6);
        p1.setPrimaryDurationUnit("months");
        p1.setRepaymentCycle("monthly");
        p1.setNumberOfRepayments(6);
        presets.add(p1);

        CalculationPreset p2 = new CalculationPreset();
        p2.setName("Business Loan - 12 Months (Monthly)");
        p2.setDescription("Business loan with reducing balance");
        p2.setInterestMethod("reducing_balance");
        p2.setInterestType("fixed");
        p2.setInterestRatePerMonth(new BigDecimal("0.025"));
        p2.setPrimaryRatePeriod("monthly");
        p2.setLoanDurationMonths(12);
        p2.setPrimaryDurationUnit("months");
        p2.setRepaymentCycle("monthly");
        p2.setNumberOfRepayments(12);
        presets.add(p2);

        CalculationPreset p3 = new CalculationPreset();
        p3.setName("Emergency Loan - 30 Days (Bullet)");
        p3.setDescription("Short-term emergency loan with single payment");
        p3.setInterestMethod("simple");
        p3.setInterestType("fixed");
        p3.setEffectiveRatePerLoan(new BigDecimal("0.05"));
        p3.setPrimaryRatePeriod("per_loan");
        p3.setLoanDurationDays(30);
        p3.setPrimaryDurationUnit("days");
        p3.setRepaymentCycle("bullet");
        p3.setNumberOfRepayments(1);
        presets.add(p3);

        CalculationPreset p4 = new CalculationPreset();
        p4.setName("Weekly Microfinance");
        p4.setDescription("Microfinance loan with weekly payments");
        p4.setInterestMethod("flat");
        p4.setInterestType("fixed");
        p4.setInterestRatePerWeek(new BigDecimal("0.02"));
        p4.setPrimaryRatePeriod("weekly");
        p4.setLoanDurationWeeks(12);
        p4.setPrimaryDurationUnit("weeks");
        p4.setRepaymentCycle("weekly");
        p4.setNumberOfRepayments(12);
        presets.add(p4);

        CalculationPreset p5 = new CalculationPreset();
        p5.setName("Asset Finance - 24 Months");
        p5.setDescription("Asset financing with bi-weekly payments");
        p5.setInterestMethod("reducing_balance");
        p5.setInterestType("fixed");
        p5.setInterestRatePerMonth(new BigDecimal("0.02"));
        p5.setPrimaryRatePeriod("monthly");
        p5.setLoanDurationMonths(24);
        p5.setPrimaryDurationUnit("months");
        p5.setRepaymentCycle("bi_weekly");
        p5.setNumberOfRepayments(52);
        presets.add(p5);

        return presets;
    }

    @Override
    public PaymentScheduleResponse generatePaymentSchedule(PaymentScheduleRequest request) {
        if (request.getPrincipalAmount() == null || request.getPrincipalAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new BadRequestException("Principal amount must be greater than 0");
        if (request.getInstallmentAmount() == null || request.getInstallmentAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new BadRequestException("Installment amount must be greater than 0");
        if (request.getNumberOfRepayments() == null || request.getNumberOfRepayments() <= 0)
            throw new BadRequestException("Number of repayments must be greater than 0");
        if (request.getFirstPaymentDate() == null || request.getFirstPaymentDate().isBlank())
            throw new BadRequestException("First payment date is required");
        if (request.getRepaymentCycle() == null || request.getRepaymentCycle().isBlank())
            throw new BadRequestException("Repayment cycle is required");

        BigDecimal principal = request.getPrincipalAmount();
        BigDecimal installmentAmt = request.getInstallmentAmount();
        BigDecimal totalInterest = request.getTotalInterest() != null ? request.getTotalInterest() : BigDecimal.ZERO;
        int numRepayments = request.getNumberOfRepayments();
        LocalDate firstDate = LocalDate.parse(request.getFirstPaymentDate(), FMT);
        String cycle = request.getRepaymentCycle();

        List<LocalDate> dueDates = generateDueDates(firstDate, cycle, numRepayments);

        BigDecimal interestPer = totalInterest.divide(BigDecimal.valueOf(numRepayments), SCALE, RoundingMode.HALF_UP);
        BigDecimal principalPer = principal.divide(BigDecimal.valueOf(numRepayments), SCALE, RoundingMode.HALF_UP);

        List<PaymentScheduleRow> schedule = new ArrayList<>();
        BigDecimal outstanding = principal;
        for (int i = 0; i < numRepayments; i++) {
            boolean last = (i == numRepayments - 1);
            BigDecimal pAmt = last ? outstanding : principalPer;
            BigDecimal iAmt = interestPer;
            BigDecimal instAmt = pAmt.add(iAmt);
            outstanding = outstanding.subtract(pAmt).max(BigDecimal.ZERO);

            PaymentScheduleRow row = new PaymentScheduleRow();
            row.setInstallmentNumber(i + 1);
            row.setDueDate(dueDates.get(i).toString());
            row.setPrincipalAmount(pAmt.setScale(SCALE, RoundingMode.HALF_UP));
            row.setInterestAmount(iAmt.setScale(SCALE, RoundingMode.HALF_UP));
            row.setInstallmentAmount(instAmt.setScale(SCALE, RoundingMode.HALF_UP));
            row.setBalanceAfter(outstanding.setScale(SCALE, RoundingMode.HALF_UP));
            schedule.add(row);
        }

        ScheduleSummary summary = new ScheduleSummary();
        summary.setTotalPayments(schedule.size());
        summary.setTotalAmount(schedule.stream().map(PaymentScheduleRow::getInstallmentAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        summary.setTotalPrincipal(schedule.stream().map(PaymentScheduleRow::getPrincipalAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        summary.setTotalInterest(schedule.stream().map(PaymentScheduleRow::getInterestAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        summary.setFirstPaymentDate(schedule.isEmpty() ? null : schedule.get(0).getDueDate());
        summary.setLastPaymentDate(schedule.isEmpty() ? null : schedule.get(schedule.size() - 1).getDueDate());

        PaymentScheduleResponse response = new PaymentScheduleResponse();
        response.setPaymentSchedule(schedule);
        response.setScheduleSummary(summary);
        return response;
    }

    @Override
    public EffectiveRatesResponse calculateEffectiveRates(EffectiveRatesRequest request) {
        if (request.getNominalRate() == null || request.getNominalRate().compareTo(BigDecimal.ZERO) < 0)
            throw new BadRequestException("Nominal rate must be greater than or equal to 0");
        if (request.getRatePeriod() == null || request.getRatePeriod().isBlank())
            throw new BadRequestException("Rate period is required");

        BigDecimal rate = request.getNominalRate();
        BigDecimal annualRate = switch (request.getRatePeriod()) {
            case "daily" -> rate.multiply(BigDecimal.valueOf(365));
            case "weekly" -> rate.multiply(BigDecimal.valueOf(52));
            case "monthly" -> rate.multiply(BigDecimal.valueOf(12));
            case "yearly" -> rate;
            default -> rate;
        };

        Map<String, BigDecimal> effectiveRates = new LinkedHashMap<>();
        effectiveRates.put("daily_compounding", powFormula(annualRate, 365, 365));
        effectiveRates.put("weekly_compounding", powFormula(annualRate, 52, 52));
        effectiveRates.put("monthly_compounding", powFormula(annualRate, 12, 12));
        effectiveRates.put("quarterly_compounding", powFormula(annualRate, 4, 4));
        effectiveRates.put("annual_compounding", annualRate.multiply(BigDecimal.valueOf(100)).setScale(SCALE, RoundingMode.HALF_UP));

        EffectiveRatesResponse.InputParameters inputParams = new EffectiveRatesResponse.InputParameters();
        inputParams.setNominalRate(rate);
        inputParams.setRatePeriod(request.getRatePeriod());
        inputParams.setCompoundingFrequency(request.getCompoundingFrequency());
        inputParams.setLoanDuration(request.getLoanDuration());
        inputParams.setDurationUnit(request.getDurationUnit());

        EffectiveRatesResponse response = new EffectiveRatesResponse();
        response.setNominalAnnualRate(annualRate.multiply(BigDecimal.valueOf(100)).setScale(SCALE, RoundingMode.HALF_UP));
        response.setEffectiveRates(effectiveRates);
        response.setInputParameters(inputParams);
        return response;
    }

    private BigDecimal powFormula(BigDecimal annualRate, int compoundingsPerYear, int n) {
        BigDecimal r = annualRate.divide(BigDecimal.valueOf(compoundingsPerYear), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusR = BigDecimal.ONE.add(r);
        BigDecimal pow = onePlusR.pow(n, MC);
        return pow.subtract(BigDecimal.ONE).multiply(BigDecimal.valueOf(100)).setScale(SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal resolvePrimaryRate(LoanCalculatorRequest req) {
        BigDecimal periodRate = switch (req.getPrimaryRatePeriod()) {
            case "daily" -> req.getInterestRatePerDay();
            case "weekly" -> req.getInterestRatePerWeek();
            case "monthly" -> req.getInterestRatePerMonth();
            case "yearly" -> req.getInterestRatePerYear();
            case "per_loan" -> req.getEffectiveRatePerLoan();
            default -> throw new BadRequestException("Invalid primary rate period: " + req.getPrimaryRatePeriod());
        };
        return periodRate != null ? periodRate : req.getPrimaryInterestRate();
    }

    private BigDecimal resolvePrimaryDuration(LoanCalculatorRequest req) {
        BigDecimal unitDuration = switch (req.getPrimaryDurationUnit()) {
            case "days" -> req.getLoanDurationDays() != null ? BigDecimal.valueOf(req.getLoanDurationDays()) : null;
            case "weeks" -> req.getLoanDurationWeeks() != null ? BigDecimal.valueOf(req.getLoanDurationWeeks()) : null;
            case "months" -> req.getLoanDurationMonths() != null ? BigDecimal.valueOf(req.getLoanDurationMonths()) : null;
            case "years" -> req.getLoanDurationYears() != null ? BigDecimal.valueOf(req.getLoanDurationYears()) : null;
            default -> throw new BadRequestException("Invalid primary duration unit: " + req.getPrimaryDurationUnit());
        };
        return unitDuration != null ? unitDuration : req.getPrimaryDuration();
    }

    private void setPrimaryRate(LoanCalculatorRequest req, BigDecimal rate, String period) {
        switch (period) {
            case "daily" -> req.setInterestRatePerDay(rate);
            case "weekly" -> req.setInterestRatePerWeek(rate);
            case "monthly" -> req.setInterestRatePerMonth(rate);
            case "yearly" -> req.setInterestRatePerYear(rate);
            case "per_loan" -> req.setEffectiveRatePerLoan(rate);
        }
    }

    private BigDecimal resolvePresetRate(CalculationPreset preset) {
        if (preset.getInterestRatePerMonth() != null) return preset.getInterestRatePerMonth();
        if (preset.getInterestRatePerWeek() != null) return preset.getInterestRatePerWeek();
        if (preset.getEffectiveRatePerLoan() != null) return preset.getEffectiveRatePerLoan();
        return BigDecimal.ZERO;
    }

    private String normalizeInterestMethod(String interestMethod) {
        return switch (interestMethod) {
            case "flat", "flat_rate" -> "flat";
            case "reducing_balance", "reducing_balance_equal_installments", "reducing_balance_equal_principal" -> "reducing_balance";
            case "simple", "interest_only" -> "simple";
            case "compound", "compound_interest_accrued", "compound_interest_equal_installments" -> "compound";
            default -> interestMethod;
        };
    }

    private BigDecimal convertRateToAnnual(BigDecimal rate, String period) {
        if (rate == null) return BigDecimal.ZERO;
        return switch (period) {
            case "daily" -> rate.multiply(BigDecimal.valueOf(365));
            case "weekly" -> rate.multiply(BigDecimal.valueOf(52));
            case "monthly" -> rate.multiply(BigDecimal.valueOf(12));
            case "yearly", "per_loan" -> rate;
            default -> rate;
        };
    }

    private BigDecimal convertRateToPeriodicRate(BigDecimal primaryRate, String ratePeriod, String repaymentCycle) {
        if (primaryRate == null) return BigDecimal.ZERO;
        BigDecimal annual = switch (ratePeriod) {
            case "daily" -> primaryRate.multiply(BigDecimal.valueOf(365));
            case "weekly" -> primaryRate.multiply(BigDecimal.valueOf(52));
            case "monthly" -> primaryRate.multiply(BigDecimal.valueOf(12));
            case "yearly" -> primaryRate;
            case "per_loan" -> primaryRate;
            default -> primaryRate;
        };
        return switch (repaymentCycle) {
            case "daily" -> annual.divide(BigDecimal.valueOf(365), 10, RoundingMode.HALF_UP);
            case "weekly" -> annual.divide(BigDecimal.valueOf(52), 10, RoundingMode.HALF_UP);
            case "monthly" -> annual.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
            case "bi_weekly" -> annual.divide(BigDecimal.valueOf(26), 10, RoundingMode.HALF_UP);
            case "quarterly" -> annual.divide(BigDecimal.valueOf(4), 10, RoundingMode.HALF_UP);
            case "semi_annually" -> annual.divide(BigDecimal.valueOf(2), 10, RoundingMode.HALF_UP);
            case "annually", "bullet" -> annual;
            default -> annual.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
        };
    }

    private BigDecimal calculateFlatTotalInterestRate(BigDecimal rate, String ratePeriod, BigDecimal duration) {
        return switch (ratePeriod) {
            case "daily" -> rate.multiply(duration.multiply(BigDecimal.valueOf(30)));
            case "weekly" -> rate.multiply(duration.multiply(BigDecimal.valueOf(30)).divide(BigDecimal.valueOf(7), 10, RoundingMode.HALF_UP));
            case "monthly" -> rate.multiply(duration);
            case "yearly" -> rate.multiply(duration.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP));
            case "per_loan" -> rate;
            default -> rate;
        };
    }

    private BigDecimal calculateEffectiveAnnualRate(BigDecimal totalRate, BigDecimal durationMonths) {
        BigDecimal durationYears = durationMonths.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
        if (durationYears.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return totalRate.divide(durationYears, 10, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateEffectiveAnnualRateFromPeriodic(BigDecimal periodicRate, String cycle) {
        int periods = switch (cycle) {
            case "daily" -> 365;
            case "weekly" -> 52;
            case "bi_weekly" -> 26;
            case "monthly" -> 12;
            case "quarterly" -> 4;
            case "semi_annually" -> 2;
            case "annually" -> 1;
            default -> 12;
        };
        if ("annually".equals(cycle)) return periodicRate;
        return BigDecimal.valueOf(Math.pow(BigDecimal.ONE.add(periodicRate).doubleValue(), periods) - 1);
    }

    private int convertDurationToRepayments(BigDecimal duration, String unit, String cycle) {
        if (duration == null) return 1;
        int dur = duration.intValue();
        return switch (unit) {
            case "days" -> switch (cycle) {
                case "daily" -> dur;
                case "weekly" -> Math.max(1, dur / 7);
                case "bi_weekly" -> Math.max(1, dur / 14);
                case "monthly" -> Math.max(1, dur / 30);
                default -> dur;
            };
            case "weeks" -> switch (cycle) {
                case "daily" -> dur * 7;
                case "weekly" -> dur;
                case "bi_weekly" -> Math.max(1, dur / 2);
                case "monthly" -> Math.max(1, dur / 4);
                default -> dur;
            };
            case "months" -> switch (cycle) {
                case "daily" -> dur * 30;
                case "weekly" -> dur * 4;
                case "bi_weekly" -> dur * 2;
                case "monthly" -> dur;
                case "quarterly" -> Math.max(1, dur / 3);
                default -> dur;
            };
            case "years" -> switch (cycle) {
                case "daily" -> dur * 365;
                case "weekly" -> dur * 52;
                case "bi_weekly" -> dur * 26;
                case "monthly" -> dur * 12;
                case "quarterly" -> dur * 4;
                default -> dur;
            };
            default -> dur;
        };
    }

    private List<LocalDate> generateDueDates(LocalDate startDate, String cycle, int count) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = startDate;
        for (int i = 0; i < count; i++) {
            dates.add(current);
            current = switch (cycle) {
                case "daily" -> current.plusDays(1);
                case "weekly" -> current.plusWeeks(1);
                case "bi_weekly" -> current.plusWeeks(2);
                case "monthly" -> current.plusMonths(1);
                case "quarterly" -> current.plusMonths(3);
                case "semi_annually" -> current.plusMonths(6);
                case "annually" -> current.plusYears(1);
                default -> current.plusMonths(1);
            };
        }
        return dates;
    }

    private LocalDate calculateFirstPaymentDate(LocalDate releaseDate, String cycle) {
        return switch (cycle) {
            case "daily" -> releaseDate.plusDays(1);
            case "weekly" -> releaseDate.plusWeeks(1);
            case "bi_weekly" -> releaseDate.plusWeeks(2);
            case "monthly", "bullet" -> releaseDate.plusMonths(1);
            case "quarterly" -> releaseDate.plusMonths(3);
            case "semi_annually" -> releaseDate.plusMonths(6);
            case "annually" -> releaseDate.plusYears(1);
            default -> releaseDate.plusMonths(1);
        };
    }

    private BigDecimal calculateReducingBalanceEMI(BigDecimal principal, BigDecimal periodRate, int n) {
        if (periodRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(n), SCALE, RoundingMode.HALF_UP);
        }
        BigDecimal onePlusR = BigDecimal.ONE.add(periodRate);
        BigDecimal pow = onePlusR.pow(n, MC);
        return principal.multiply(periodRate).multiply(pow).divide(pow.subtract(BigDecimal.ONE), SCALE, RoundingMode.HALF_UP);
    }

    private List<InstallmentRow> buildNodeSchedule(
            BigDecimal principal,
            BigDecimal installmentAmount,
            BigDecimal totalInterest,
            int numberOfRepayments,
            List<LocalDate> dueDates,
            String interestMethod,
            BigDecimal principalPerInstallment,
            BigDecimal interestPerInstallment,
            BigDecimal periodicRate
    ) {
        List<InstallmentRow> rows = new ArrayList<>();
        BigDecimal remaining = principal;

        for (int i = 0; i < numberOfRepayments; i++) {
            boolean last = i == numberOfRepayments - 1;
            BigDecimal principalPayment;
            BigDecimal interestPayment;
            BigDecimal currentInstallment;

            if ("flat".equals(interestMethod)) {
                principalPayment = principalPerInstallment;
                interestPayment = interestPerInstallment;
                currentInstallment = installmentAmount;
            } else if ("reducing_balance".equals(interestMethod)) {
                interestPayment = remaining.multiply(periodicRate != null ? periodicRate : BigDecimal.ZERO);
                principalPayment = installmentAmount.subtract(interestPayment);
                currentInstallment = installmentAmount;
                if (last) {
                    principalPayment = remaining;
                    currentInstallment = principalPayment.add(interestPayment);
                }
            } else {
                principalPayment = principal.divide(BigDecimal.valueOf(numberOfRepayments), 10, RoundingMode.HALF_UP);
                interestPayment = totalInterest.divide(BigDecimal.valueOf(numberOfRepayments), 10, RoundingMode.HALF_UP);
                currentInstallment = installmentAmount;
            }

            remaining = remaining.subtract(principalPayment).max(BigDecimal.ZERO);
            rows.add(buildRow(i + 1, dueDates.get(i), principalPayment, interestPayment, currentInstallment, remaining));
        }
        return rows;
    }

    private List<InstallmentRow> buildFlatSchedule(BigDecimal principal, BigDecimal periodRate, int n, List<LocalDate> dueDates) {
        BigDecimal totalInterest = principal.multiply(periodRate).multiply(BigDecimal.valueOf(n));
        BigDecimal interestPer = totalInterest.divide(BigDecimal.valueOf(n), SCALE, RoundingMode.HALF_UP);
        BigDecimal principalPer = principal.divide(BigDecimal.valueOf(n), SCALE, RoundingMode.HALF_UP);
        BigDecimal remaining = principal;
        List<InstallmentRow> rows = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            boolean last = (i == n - 1);
            BigDecimal pDue = last ? remaining : principalPer;
            BigDecimal iDue = last ? totalInterest.subtract(interestPer.multiply(BigDecimal.valueOf(n - 1))) : interestPer;
            remaining = remaining.subtract(pDue).max(BigDecimal.ZERO);
            rows.add(buildRow(i + 1, dueDates.get(i), pDue, iDue, pDue.add(iDue), remaining));
        }
        return rows;
    }

    private List<InstallmentRow> buildReducingBalanceSchedule(BigDecimal principal, BigDecimal periodRate, BigDecimal emi, int n, List<LocalDate> dueDates) {
        BigDecimal outstanding = principal;
        List<InstallmentRow> rows = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            boolean last = (i == n - 1);
            BigDecimal iDue = outstanding.multiply(periodRate).setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal pDue = last ? outstanding : emi.subtract(iDue).setScale(SCALE, RoundingMode.HALF_UP);
            outstanding = outstanding.subtract(pDue).max(BigDecimal.ZERO);
            rows.add(buildRow(i + 1, dueDates.get(i), pDue, iDue, pDue.add(iDue), outstanding));
        }
        return rows;
    }

    private InstallmentRow buildRow(int number, LocalDate dueDate, BigDecimal principal, BigDecimal interest, BigDecimal total, BigDecimal balance) {
        InstallmentRow row = new InstallmentRow();
        row.setInstallmentNumber(number);
        row.setDueDate(dueDate.toString());
        row.setPrincipalAmount(principal.setScale(SCALE, RoundingMode.HALF_UP));
        row.setInterestAmount(interest.setScale(SCALE, RoundingMode.HALF_UP));
        row.setInstallmentAmount(total.setScale(SCALE, RoundingMode.HALF_UP));
        row.setBalanceAfter(balance.setScale(SCALE, RoundingMode.HALF_UP));
        return row;
    }

    private InputParameters buildInputParameters(LoanCalculatorRequest req) {
        InputParameters ip = new InputParameters();
        ip.setLoanProductId(req.getLoanProductId());
        ip.setLoanProductName(null);
        if (req.getLoanProductId() != null) {
            loanProductRepository.findById(req.getLoanProductId()).ifPresent(p -> ip.setLoanProductName(p.getName()));
        }
        ip.setPrincipalAmount(req.getPrincipalAmount());
        ip.setLoanReleaseDate(req.getLoanReleaseDate());
        ip.setInterestMethod(req.getInterestMethod());
        ip.setInterestType(req.getInterestType());

        LoanCalculatorResponse.InterestRates ir = new LoanCalculatorResponse.InterestRates();
        ir.setPerDay(req.getInterestRatePerDay());
        ir.setPerWeek(req.getInterestRatePerWeek());
        ir.setPerMonth(req.getInterestRatePerMonth());
        ir.setPerYear(req.getInterestRatePerYear());
        ir.setPerLoan(req.getEffectiveRatePerLoan());
        ip.setInterestRates(ir);

        LoanCalculatorResponse.PrimaryRate pr = new LoanCalculatorResponse.PrimaryRate();
        pr.setRate(resolvePrimaryRate(req));
        pr.setPeriod(req.getPrimaryRatePeriod());
        ip.setPrimaryRate(pr);

        LoanCalculatorResponse.LoanDuration ld = new LoanCalculatorResponse.LoanDuration();
        ld.setDays(req.getLoanDurationDays());
        ld.setWeeks(req.getLoanDurationWeeks());
        ld.setMonths(req.getLoanDurationMonths());
        ld.setYears(req.getLoanDurationYears());
        ip.setLoanDuration(ld);

        LoanCalculatorResponse.PrimaryDuration pd = new LoanCalculatorResponse.PrimaryDuration();
        pd.setValue(resolvePrimaryDuration(req));
        pd.setUnit(req.getPrimaryDurationUnit());
        ip.setPrimaryDuration(pd);

        ip.setRepaymentCycle(req.getRepaymentCycle());
        ip.setNumberOfRepayments(req.getNumberOfRepayments());
        return ip;
    }

    private void normalizeRequest(LoanCalculatorRequest request) {
        if (request.getPrincipal() != null && request.getPrincipalAmount() == null) {
            request.setPrincipalAmount(request.getPrincipal());
        }
        if (request.getDisbursementDate() != null && request.getLoanReleaseDate() == null) {
            request.setLoanReleaseDate(request.getDisbursementDate());
        }
        if (request.getInterestCalculationMethod() != null && request.getInterestMethod() == null) {
            request.setInterestMethod(request.getInterestCalculationMethod());
        }
        if (request.getRepaymentFrequency() != null && request.getRepaymentCycle() == null) {
            request.setRepaymentCycle(request.getRepaymentFrequency());
        }
        if (request.getAnnualInterestRate() != null && request.getPrimaryInterestRate() == null) {
            request.setPrimaryInterestRate(request.getAnnualInterestRate());
        }
        if (request.getTermMonths() != null && request.getPrimaryDuration() == null) {
            request.setPrimaryDuration(BigDecimal.valueOf(request.getTermMonths()));
            if (request.getPrimaryDurationUnit() == null) request.setPrimaryDurationUnit("months");
        }
        if (request.getPrimaryRatePeriod() == null && request.getAnnualInterestRate() != null) {
            request.setPrimaryRatePeriod("monthly");
            request.setInterestRatePerMonth(request.getAnnualInterestRate().divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP));
        }
        if (request.getPrimaryDurationUnit() == null) {
            request.setPrimaryDurationUnit("months");
        }
        if (request.getPrimaryDuration() != null && request.getLoanDurationMonths() == null && "months".equals(request.getPrimaryDurationUnit())) {
            request.setLoanDurationMonths(request.getPrimaryDuration().intValue());
        }
    }

    private void validateRequest(LoanCalculatorRequest request) {
        if (request == null) throw new BadRequestException("Calculator request is required");
        if (request.getPrincipalAmount() == null || request.getPrincipalAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new BadRequestException("Principal amount must be greater than 0");
        if (request.getPrimaryRatePeriod() == null || request.getPrimaryRatePeriod().isBlank())
            throw new BadRequestException("Primary rate period is required");
        if (request.getPrimaryDurationUnit() == null || request.getPrimaryDurationUnit().isBlank())
            throw new BadRequestException("Primary duration unit is required");
        if (request.getInterestMethod() == null || request.getInterestMethod().isBlank())
            throw new BadRequestException("Interest method is required");
        if (request.getRepaymentCycle() == null || request.getRepaymentCycle().isBlank())
            throw new BadRequestException("Repayment cycle is required");
        BigDecimal rate = resolvePrimaryRate(request);
        if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0)
            throw new BadRequestException("Interest rate for the specified period must be provided and >= 0");
        BigDecimal duration = resolvePrimaryDuration(request);
        if (duration == null || duration.compareTo(BigDecimal.ZERO) <= 0)
            throw new BadRequestException("Duration for the specified unit must be > 0");
    }
}
