package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.loan_products.entity.LoanProduct.InterestCalculationMethod;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RepaymentScheduleGeneratorTest {

    @Test
    void flatMonthlyScheduleUsesInterestRateAsMonthlyRate() {
        LoanRepaymentScheduleRepository repository = mock(LoanRepaymentScheduleRepository.class);
        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        RepaymentScheduleGenerator generator = new RepaymentScheduleGenerator(repository);
        Loan loan = new Loan();
        loan.setApprovedAmount(new BigDecimal("2000000.00"));
        loan.setInterestRate(new BigDecimal("12.00"));
        loan.setLoanTermMonths(12);
        loan.setInterestRateMethod(InterestCalculationMethod.FLAT_RATE);
        loan.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
        loan.setFirstRepaymentDate(LocalDate.of(2026, 1, 1));

        List<LoanRepaymentSchedule> schedules = generator.generate(loan);

        assertEquals(12, schedules.size());
        assertEquals(new BigDecimal("166666.67"), schedules.get(0).getPrincipalDue());
        assertEquals(new BigDecimal("240000.00"), schedules.get(0).getInterestDue());
        assertEquals(new BigDecimal("406666.67"), schedules.get(0).getTotalDue());
    }
}
