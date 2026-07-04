package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.InterestCalculationMethod;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class RepaymentScheduleGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(RepaymentScheduleGenerator.class);
    private static final MathContext MC = new MathContext(10, RoundingMode.HALF_UP);
    private static final int SCALE = 2;

    private final LoanRepaymentScheduleRepository scheduleRepository;

    public RepaymentScheduleGenerator(LoanRepaymentScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    public List<LoanRepaymentSchedule> generate(Loan loan) {
        if (loan == null) {
            throw new BadRequestException("Loan is required to generate repayment schedule");
        }

        BigDecimal principal = loan.getApprovedAmount() != null ? loan.getApprovedAmount() : loan.getAppliedAmount();
        BigDecimal periodRate = loan.getInterestRate();
        InterestCalculationMethod method = loan.getInterestRateMethod() != null
                ? loan.getInterestRateMethod()
                : InterestCalculationMethod.REDUCING_BALANCE_EQUAL_INSTALLMENTS;
        RepaymentFrequency frequency = loan.getRepaymentFrequency() != null
                ? loan.getRepaymentFrequency()
                : RepaymentFrequency.MONTHLY;
        int termMonths = loan.getLoanTermMonths() != null ? loan.getLoanTermMonths() : 1;

        validateScheduleInputs(loan, principal, periodRate, termMonths);

        int numberOfInstallments = calculateNumberOfInstallments(termMonths, frequency);
        if (numberOfInstallments < 1) {
            throw new BadRequestException("Unable to determine number of installments");
        }

        List<InstallmentPlan> plan = switch (method) {
            case FLAT_RATE -> calculateFlat(principal, periodRate, numberOfInstallments);
            case REDUCING_BALANCE_EQUAL_INSTALLMENTS -> calculateReducingBalanceEqualInstallments(
                    principal,
                    periodRate,
                    numberOfInstallments
            );
            case REDUCING_BALANCE_EQUAL_PRINCIPAL -> calculateReducingBalanceEqualPrincipal(
                    principal,
                    periodRate,
                    numberOfInstallments
            );
            case INTEREST_ONLY -> calculateInterestOnly(principal, periodRate, numberOfInstallments);
            case COMPOUND_INTEREST_ACCRUED -> calculateCompoundAccrued(principal, periodRate, numberOfInstallments);
            case COMPOUND_INTEREST_EQUAL_INSTALLMENTS -> calculateReducingBalanceEqualInstallments(
                    principal,
                    periodRate,
                    numberOfInstallments
            );
        };

        if (plan.isEmpty()) {
            throw new BadRequestException("Failed to generate repayment schedule");
        }

        LocalDate firstDueDate = loan.getFirstRepaymentDate();
        if (firstDueDate == null) {
            firstDueDate = LocalDate.now().plusMonths(1);
        }

        List<LoanRepaymentSchedule> schedules = new ArrayList<>();
        for (int i = 0; i < plan.size(); i++) {
            InstallmentPlan installment = plan.get(i);
            LocalDate dueDate = calculateDueDate(firstDueDate, i, frequency);

            LoanRepaymentSchedule schedule = new LoanRepaymentSchedule();
            schedule.setLoan(loan);
            schedule.setInstallmentNumber(i + 1);
            schedule.setDueDate(dueDate);
            schedule.setPrincipalDue(installment.principal);
            schedule.setInterestDue(installment.interest);
            schedule.setFeesDue(BigDecimal.ZERO);
            schedule.setPenaltyAmount(BigDecimal.ZERO);
            schedule.setTotalDue(installment.principal.add(installment.interest));
            schedule.setPrincipalPaid(BigDecimal.ZERO);
            schedule.setInterestPaid(BigDecimal.ZERO);
            schedule.setFeesPaid(BigDecimal.ZERO);
            schedule.setPenaltyPaid(BigDecimal.ZERO);
            schedule.setTotalPaid(BigDecimal.ZERO);
            schedule.setBalanceAfter(installment.balanceAfter);
            schedule.setStatus(LoanRepaymentSchedule.ScheduleStatus.PENDING);

            schedules.add(schedule);
        }

        try {
            return scheduleRepository.saveAll(schedules);
        } catch (RuntimeException exception) {
            LOGGER.error(
                    "Failed to save repayment schedule for loanId={}, loanNumber={}, loanAccount={}, installments={}",
                    loan.getId(),
                    loan.getLoanNumber(),
                    loan.getLoanAccount(),
                    schedules.size(),
                    exception
            );
            throw exception;
        }
    }

    private void validateScheduleInputs(Loan loan, BigDecimal principal, BigDecimal periodRate, int termMonths) {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Approved or applied amount is required to generate repayment schedule");
        }
        if (periodRate == null || periodRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Interest rate is required to generate repayment schedule");
        }
        if (termMonths <= 0) {
            throw new BadRequestException("Loan term must be greater than 0 to generate repayment schedule");
        }

        LOGGER.info(
                "Generating repayment schedule for loanId={}, loanNumber={}, principal={}, periodRate={}, termMonths={}, frequency={}, method={}",
                loan.getId(),
                loan.getLoanNumber(),
                principal,
                periodRate,
                termMonths,
                loan.getRepaymentFrequency(),
                loan.getInterestRateMethod()
        );
    }

    private List<InstallmentPlan> calculateFlat(BigDecimal principal, BigDecimal periodRate, int numInstallments) {
        BigDecimal installmentRate = toDecimalRate(periodRate);
        BigDecimal totalInterest = principal.multiply(installmentRate).multiply(BigDecimal.valueOf(numInstallments));
        BigDecimal totalPrincipalPlusInterest = principal.add(totalInterest);

        BigDecimal principalPerInstallment = principal.divide(BigDecimal.valueOf(numInstallments), 10, RoundingMode.HALF_UP);
        BigDecimal interestPerInstallment = totalInterest.divide(BigDecimal.valueOf(numInstallments), 10, RoundingMode.HALF_UP);

        List<InstallmentPlan> plans = new ArrayList<>();
        BigDecimal remainingPrincipal = principal;

        for (int i = 0; i < numInstallments; i++) {
            boolean isLast = (i == numInstallments - 1);

            BigDecimal principalDue = isLast
                    ? remainingPrincipal
                    : principalPerInstallment.setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal interestDue = isLast
                    ? totalPrincipalPlusInterest.subtract(
                            principalPerInstallment.multiply(BigDecimal.valueOf(numInstallments - 1))
                                    .add(interestPerInstallment.multiply(BigDecimal.valueOf(numInstallments - 1)))
                                    .add(principalDue))
                    : interestPerInstallment.setScale(SCALE, RoundingMode.HALF_UP);

            if (isLast) {
                interestDue = totalInterest.subtract(
                        interestPerInstallment.multiply(BigDecimal.valueOf(numInstallments - 1))
                                .setScale(SCALE, RoundingMode.HALF_UP)
                );
                interestDue = interestDue.max(BigDecimal.ZERO);
            }

            remainingPrincipal = remainingPrincipal.subtract(principalDue);
            BigDecimal balanceAfter = remainingPrincipal.max(BigDecimal.ZERO);

            plans.add(new InstallmentPlan(principalDue, interestDue, balanceAfter));
        }

        return plans;
    }

    private List<InstallmentPlan> calculateReducingBalanceEqualInstallments(
            BigDecimal principal,
            BigDecimal periodRate,
            int numInstallments
    ) {
        BigDecimal installmentRate = toDecimalRate(periodRate);

        BigDecimal emi;
        if (installmentRate.compareTo(BigDecimal.ZERO) == 0) {
            emi = principal.divide(BigDecimal.valueOf(numInstallments), SCALE, RoundingMode.HALF_UP);
        } else {
            BigDecimal onePlusR = BigDecimal.ONE.add(installmentRate);
            BigDecimal pow = onePlusR.pow(numInstallments, MC);
            emi = principal.multiply(installmentRate).multiply(pow)
                    .divide(pow.subtract(BigDecimal.ONE), SCALE, RoundingMode.HALF_UP);
        }

        List<InstallmentPlan> plans = new ArrayList<>();
        BigDecimal outstanding = principal;

        for (int i = 0; i < numInstallments; i++) {
            boolean isLast = (i == numInstallments - 1);

            BigDecimal interestDue = outstanding.multiply(installmentRate).setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal principalDue = isLast ? outstanding : emi.subtract(interestDue).setScale(SCALE, RoundingMode.HALF_UP);

            if (isLast) {
                principalDue = outstanding;
                interestDue = interestDue.max(BigDecimal.ZERO);
            }

            BigDecimal totalDue = principalDue.add(interestDue);
            outstanding = outstanding.subtract(principalDue);
            BigDecimal balanceAfter = outstanding.max(BigDecimal.ZERO);

            plans.add(new InstallmentPlan(principalDue, interestDue, balanceAfter));
        }

        return plans;
    }

    private List<InstallmentPlan> calculateReducingBalanceEqualPrincipal(
            BigDecimal principal,
            BigDecimal periodRate,
            int numInstallments
    ) {
        BigDecimal installmentRate = toDecimalRate(periodRate);
        BigDecimal principalPerInstallment = principal.divide(BigDecimal.valueOf(numInstallments), 10, RoundingMode.HALF_UP);
        BigDecimal outstanding = principal;
        List<InstallmentPlan> plans = new ArrayList<>();

        for (int i = 0; i < numInstallments; i++) {
            boolean isLast = (i == numInstallments - 1);
            BigDecimal principalDue = isLast ? outstanding : principalPerInstallment.setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal interestDue = outstanding.multiply(installmentRate).setScale(SCALE, RoundingMode.HALF_UP);
            outstanding = outstanding.subtract(principalDue);
            plans.add(new InstallmentPlan(principalDue, interestDue, outstanding.max(BigDecimal.ZERO)));
        }

        return plans;
    }

    private List<InstallmentPlan> calculateInterestOnly(BigDecimal principal, BigDecimal periodRate, int numInstallments) {
        BigDecimal installmentRate = toDecimalRate(periodRate);
        BigDecimal interestDue = principal.multiply(installmentRate).setScale(SCALE, RoundingMode.HALF_UP);
        List<InstallmentPlan> plans = new ArrayList<>();

        for (int i = 0; i < numInstallments; i++) {
            boolean isLast = (i == numInstallments - 1);
            BigDecimal principalDue = isLast ? principal : BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal balanceAfter = isLast ? BigDecimal.ZERO : principal;
            plans.add(new InstallmentPlan(principalDue, interestDue, balanceAfter));
        }

        return plans;
    }

    private List<InstallmentPlan> calculateCompoundAccrued(
            BigDecimal principal,
            BigDecimal periodRate,
            int numInstallments
    ) {
        BigDecimal installmentRate = toDecimalRate(periodRate);
        BigDecimal outstanding = principal;
        List<InstallmentPlan> plans = new ArrayList<>();

        for (int i = 0; i < numInstallments; i++) {
            boolean isLast = (i == numInstallments - 1);
            BigDecimal interestDue = outstanding.multiply(installmentRate).setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal principalDue = isLast ? outstanding : BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal balanceAfter = isLast ? BigDecimal.ZERO : outstanding.add(interestDue);
            plans.add(new InstallmentPlan(principalDue, interestDue, balanceAfter));
            outstanding = balanceAfter;
        }

        return plans;
    }

    private BigDecimal toDecimalRate(BigDecimal periodRate) {
        return periodRate.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
    }

    private int calculateNumberOfInstallments(int termMonths, RepaymentFrequency frequency) {
        return switch (frequency) {
            case MONTHLY -> termMonths;
            case WEEKLY -> termMonths * 4;
            case BI_WEEKLY -> termMonths * 2;
            case QUARTERLY -> Math.max(1, termMonths / 3);
            case DAILY -> termMonths * 30;
            case LUMP_SUM -> 1;
        };
    }

    private LocalDate calculateDueDate(LocalDate firstDueDate, int index, RepaymentFrequency frequency) {
        return switch (frequency) {
            case MONTHLY -> firstDueDate.plusMonths(index);
            case WEEKLY -> firstDueDate.plusWeeks(index);
            case BI_WEEKLY -> firstDueDate.plusWeeks(index * 2L);
            case QUARTERLY -> firstDueDate.plusMonths(index * 3L);
            case DAILY -> firstDueDate.plusDays(index);
            case LUMP_SUM -> firstDueDate;
        };
    }

    private record InstallmentPlan(BigDecimal principal, BigDecimal interest, BigDecimal balanceAfter) {}
}
