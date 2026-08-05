package org.example.iam_charity_backend.loans.penalty.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyCalculationBase;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyFrequency;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltySource;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyType;
import org.example.iam_charity_backend.users.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "loan_penalty_settings",
        uniqueConstraints = @UniqueConstraint(name = "uk_loan_penalty_settings_loan", columnNames = "loan_id")
)
public class LoanPenaltyOverride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(nullable = false)
    private Boolean lateRepaymentEnabled = false;

    private Integer lateRepaymentGracePeriodDays;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PenaltyType lateRepaymentPenaltyType;

    @Column(precision = 15, scale = 2)
    private BigDecimal lateRepaymentPenaltyRate;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PenaltyFrequency lateRepaymentFrequency;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private PenaltyCalculationBase lateRepaymentCalculationBase;

    @Column(precision = 15, scale = 2)
    private BigDecimal lateRepaymentMaximumPenalty;

    @Column(nullable = false)
    private Boolean afterMaturityEnabled = false;

    private Integer afterMaturityGracePeriodDays;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PenaltyType afterMaturityPenaltyType;

    @Column(precision = 15, scale = 2)
    private BigDecimal afterMaturityPenaltyRate;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PenaltyFrequency afterMaturityFrequency;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private PenaltyCalculationBase afterMaturityCalculationBase;

    @Column(precision = 15, scale = 2)
    private BigDecimal afterMaturityMaximumPenalty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "income_account_id")
    private ChartOfAccount incomeAccount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PenaltySource settingsSource = PenaltySource.PRODUCT_SNAPSHOT;

    private LocalDate effectiveFrom;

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
}
