package org.example.iam_charity_backend.loan_products.entity;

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
import org.example.iam_charity_backend.loan_products.entity.converter.FeeTypeConverter;
import org.example.iam_charity_backend.loan_products.entity.converter.InterestCalculationMethodConverter;
import org.example.iam_charity_backend.loan_products.entity.converter.RepaymentFrequencyConverter;
import org.example.iam_charity_backend.loan_products.entity.converter.TermUnitConverter;
import org.example.iam_charity_backend.users.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "loan_products",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_loan_products_name", columnNames = "name"),
                @UniqueConstraint(name = "uk_loan_products_code", columnNames = "code")
        }
)
public class LoanProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal nominalInterestRate;

    @Convert(converter = InterestCalculationMethodConverter.class)
    @Column(nullable = false, length = 40)
    private InterestCalculationMethod interestCalculationMethod = InterestCalculationMethod.REDUCING_BALANCE_EQUAL_INSTALLMENTS;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal minAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal maxAmount;

    @Column(nullable = false)
    private Integer minTerm;

    @Column(nullable = false)
    private Integer maxTerm;

    @Convert(converter = TermUnitConverter.class)
    @Column(nullable = false, length = 20)
    private TermUnit termUnit = TermUnit.MONTHS;

    @Convert(converter = RepaymentFrequencyConverter.class)
    @Column(nullable = false, length = 20)
    private RepaymentFrequency defaultFrequency = RepaymentFrequency.MONTHLY;

    @Convert(converter = FeeTypeConverter.class)
    @Column(nullable = false, length = 30)
    private FeeType applicationFeeType = FeeType.PERCENTAGE;

    @Column(precision = 5, scale = 2)
    private BigDecimal applicationFeeRate;

    @Column(precision = 15, scale = 2)
    private BigDecimal applicationFeeFixed;

    @Convert(converter = FeeTypeConverter.class)
    @Column(nullable = false, length = 30)
    private FeeType disbursementFeeType = FeeType.PERCENTAGE;

    @Column(precision = 5, scale = 2)
    private BigDecimal disbursementFeeRate;

    @Column(precision = 15, scale = 2)
    private BigDecimal disbursementFeeFixed;

    @Column(nullable = false)
    private Boolean requiresCollateral = false;

    @Column(nullable = false)
    private Boolean requiresGuarantor = false;

    @Column(nullable = false)
    private Boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum InterestCalculationMethod {
        FLAT_RATE("flat_rate"),
        REDUCING_BALANCE_EQUAL_INSTALLMENTS("reducing_balance_equal_installments"),
        REDUCING_BALANCE_EQUAL_PRINCIPAL("reducing_balance_equal_principal"),
        INTEREST_ONLY("interest_only"),
        COMPOUND_INTEREST_ACCRUED("compound_interest_accrued"),
        COMPOUND_INTEREST_EQUAL_INSTALLMENTS("compound_interest_equal_installments");

        private final String databaseValue;

        InterestCalculationMethod(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static InterestCalculationMethod fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            if (databaseValue.equalsIgnoreCase("flat")) {
                return FLAT_RATE;
            }
            if (databaseValue.equalsIgnoreCase("reducing_balance")) {
                return REDUCING_BALANCE_EQUAL_INSTALLMENTS;
            }
            if (databaseValue.equalsIgnoreCase("compound")) {
                return COMPOUND_INTEREST_EQUAL_INSTALLMENTS;
            }
            for (InterestCalculationMethod method : values()) {
                if (method.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return method;
                }
            }
            throw new IllegalArgumentException("Unknown interest calculation method: " + databaseValue);
        }
    }

    public enum TermUnit {
        DAYS("days"),
        WEEKS("weeks"),
        MONTHS("months"),
        YEARS("years");

        private final String databaseValue;

        TermUnit(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static TermUnit fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (TermUnit unit : values()) {
                if (unit.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return unit;
                }
            }
            throw new IllegalArgumentException("Unknown term unit: " + databaseValue);
        }
    }

    public enum RepaymentFrequency {
        DAILY("daily"),
        WEEKLY("weekly"),
        BI_WEEKLY("bi_weekly"),
        MONTHLY("monthly"),
        QUARTERLY("quarterly"),
        LUMP_SUM("lump_sum");

        private final String databaseValue;

        RepaymentFrequency(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static RepaymentFrequency fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (RepaymentFrequency frequency : values()) {
                if (frequency.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return frequency;
                }
            }
            throw new IllegalArgumentException("Unknown repayment frequency: " + databaseValue);
        }
    }

    public enum FeeType {
        PERCENTAGE("percentage"),
        FIXED_AMOUNT("fixed_amount");

        private final String databaseValue;

        FeeType(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static FeeType fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (FeeType feeType : values()) {
                if (feeType.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return feeType;
                }
            }
            throw new IllegalArgumentException("Unknown fee type: " + databaseValue);
        }
    }
}
