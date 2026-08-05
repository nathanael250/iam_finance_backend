package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class LoanDataMigration implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(LoanDataMigration.class);

    private final LoanRepository loanRepository;
    private final LoanRepaymentScheduleRepository scheduleRepository;

    public LoanDataMigration(LoanRepository loanRepository, LoanRepaymentScheduleRepository scheduleRepository) {
        this.loanRepository = loanRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        List<Loan> loans = loanRepository.findAll();
        int updated = 0;
        for (Loan loan : loans) {
            if (!hasFinalRepaymentSchedule(loan)) {
                continue;
            }
            List<LoanRepaymentSchedule> schedules = scheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loan.getId());

            BigDecimal totalPrincipalPaid = BigDecimal.ZERO;
            BigDecimal totalInterestPaid = BigDecimal.ZERO;
            BigDecimal totalFeesPaid = BigDecimal.ZERO;
            BigDecimal totalAmountPaid = BigDecimal.ZERO;
            BigDecimal remainingPrincipal = BigDecimal.ZERO;
            BigDecimal remainingInterest = BigDecimal.ZERO;
            BigDecimal remainingFees = BigDecimal.ZERO;
            int paidInstallments = 0;
            int outstandingInstallments = 0;

            for (LoanRepaymentSchedule s : schedules) {
                totalPrincipalPaid = totalPrincipalPaid.add(s.getPrincipalPaid());
                totalInterestPaid = totalInterestPaid.add(s.getInterestPaid());
                totalFeesPaid = totalFeesPaid.add(s.getFeesPaid());
                totalAmountPaid = totalAmountPaid.add(s.getTotalPaid());

                remainingPrincipal = remainingPrincipal.add(s.getPrincipalDue().subtract(s.getPrincipalPaid()));
                remainingInterest = remainingInterest.add(s.getInterestDue().subtract(s.getInterestPaid()));
                remainingFees = remainingFees.add(s.getFeesDue().subtract(s.getFeesPaid()));

                if (s.getStatus() == LoanRepaymentSchedule.ScheduleStatus.PAID) {
                    paidInstallments++;
                } else {
                    outstandingInstallments++;
                }
            }

            BigDecimal newLoanBalance = remainingPrincipal.add(remainingInterest).add(remainingFees);

            if (loan.getTotalAmountPaid() == null || loan.getTotalAmountPaid().compareTo(totalAmountPaid) != 0
                    || loan.getLoanBalance() == null || loan.getLoanBalance().compareTo(newLoanBalance) != 0) {
                loan.setTotalAmountPaid(totalAmountPaid);
                loan.setLoanBalance(newLoanBalance);
                loan.setPrincipalBalance(remainingPrincipal);
                loan.setInterestBalance(remainingInterest);
                loan.setInstallmentsPaid(paidInstallments);
                loan.setInstallmentsOutstanding(outstandingInstallments);
                loanRepository.save(loan);
                updated++;
                log.info("Backfilled loan {}: totalAmountPaid={}, loanBalance={}", loan.getLoanNumber(), totalAmountPaid, newLoanBalance);
            }
        }
        log.info("Loan data migration complete: {}/{} loans updated", updated, loans.size());
    }

    private boolean hasFinalRepaymentSchedule(Loan loan) {
        return loan.getStatus() == LoanStatus.DISBURSED
                || loan.getStatus() == LoanStatus.ACTIVE
                || loan.getStatus() == LoanStatus.COMPLETED
                || loan.getStatus() == LoanStatus.DEFAULTED
                || loan.getStatus() == LoanStatus.WRITTEN_OFF;
    }
}
