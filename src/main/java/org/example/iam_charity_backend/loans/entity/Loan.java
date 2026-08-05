package org.example.iam_charity_backend.loans.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.InterestCalculationMethod;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loan_products.entity.converter.InterestCalculationMethodConverter;
import org.example.iam_charity_backend.loan_products.entity.converter.RepaymentFrequencyConverter;
import org.example.iam_charity_backend.loans.entity.converter.EconomicSectorConverter;
import org.example.iam_charity_backend.loans.entity.converter.LoanStatusConverter;
import org.example.iam_charity_backend.disbursers.entity.Disburser;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer;
import org.example.iam_charity_backend.users.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "loans",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_loans_loan_number", columnNames = "loan_number"),
                @UniqueConstraint(name = "uk_loans_loan_account", columnNames = "loan_account")
        }
)
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrower_id", nullable = false)
    private Borrower borrower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_product_id")
    private LoanProduct loanProduct;

    @Column(nullable = false, length = 30)
    private String loanNumber;

    @Column(nullable = false, length = 30)
    private String loanAccount;

    @Column(columnDefinition = "TEXT")
    private String loanPurpose;

    @Convert(converter = EconomicSectorConverter.class)
    @Column(nullable = false, length = 30)
    private EconomicSector economicSector = EconomicSector.OTHER;

    @Column(precision = 15, scale = 2)
    private BigDecimal appliedAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal disbursedAmount;

    @Column(precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Convert(converter = InterestCalculationMethodConverter.class)
    @Column(nullable = false, length = 40)
    private InterestCalculationMethod interestRateMethod = InterestCalculationMethod.REDUCING_BALANCE_EQUAL_INSTALLMENTS;

    @Column(length = 3)
    private String currency = "RWF";

    private Integer loanTermMonths;

    private LocalDate maturityDate;

    @Convert(converter = RepaymentFrequencyConverter.class)
    @Column(nullable = false, length = 20)
    private RepaymentFrequency repaymentFrequency = RepaymentFrequency.MONTHLY;

    @Convert(converter = LoanStatusConverter.class)
    @Column(nullable = false, length = 30)
    private LoanStatus status = LoanStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_officer_id")
    private LoanOfficer loanOfficer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by")
    private User submittedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disbursed_by")
    private Disburser disbursedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "returned_by")
    private User returnedBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime applicationDate;

    private LocalDateTime approvalDate;

    private LocalDateTime submittedAt;

    private LocalDateTime disbursementDate;

    private LocalDateTime returnedAt;

    private LocalDate firstRepaymentDate;

    private LocalDate lastPaymentDate;

    @Column(precision = 15, scale = 2)
    private BigDecimal loanBalance;

    @Column(precision = 15, scale = 2)
    private BigDecimal totalAmountPaid = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal principalBalance;

    @Column(precision = 15, scale = 2)
    private BigDecimal interestBalance;

    @Column(nullable = false)
    private Integer installmentsPaid = 0;

    @Column(nullable = false)
    private Integer installmentsOutstanding = 0;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(columnDefinition = "TEXT")
    private String returnReason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        applicationDate = applicationDate == null ? now : applicationDate;
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum EconomicSector {
        AGRICULTURE("agriculture"),
        MANUFACTURING("manufacturing"),
        TRADE("trade"),
        SERVICES("services"),
        TRANSPORT("transport"),
        CONSTRUCTION("construction"),
        EDUCATION("education"),
        HEALTH("health"),
        OTHER("other");

        private final String databaseValue;

        EconomicSector(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static EconomicSector fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (EconomicSector sector : values()) {
                if (sector.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return sector;
                }
            }
            throw new IllegalArgumentException("Unknown economic sector: " + databaseValue);
        }
    }

    public enum LoanStatus {
        DRAFT("draft"),
        PENDING("pending"),
        PENDING_APPROVAL("pending_approval"),
        UNDER_REVIEW("under_review"),
        RETURNED("returned"),
        APPROVED("approved"),
        DISBURSED("disbursed"),
        ACTIVE("active"),
        COMPLETED("completed"),
        DEFAULTED("defaulted"),
        REJECTED("rejected"),
        WRITTEN_OFF("written_off");

        private final String databaseValue;

        LoanStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static LoanStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (LoanStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown loan status: " + databaseValue);
        }
    }
}
