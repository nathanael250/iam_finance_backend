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
import org.example.iam_charity_backend.loans.entity.converter.RepaymentScheduleStatusConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "loan_repayment_schedules",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_schedule_loan_installment", columnNames = {"loan_id", "installment_number"})
        }
)
public class LoanRepaymentSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(name = "installment_number", nullable = false)
    private Integer installmentNumber;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal principalDue;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal interestDue;

    @Column(precision = 15, scale = 2)
    private BigDecimal feesDue = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal penaltyAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalDue;

    @Column(precision = 15, scale = 2)
    private BigDecimal principalPaid = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal interestPaid = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal feesPaid = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal penaltyPaid = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal totalPaid = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    @Convert(converter = RepaymentScheduleStatusConverter.class)
    @Column(nullable = false, length = 30)
    private ScheduleStatus status = ScheduleStatus.PENDING;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Column(name = "days_overdue")
    private Integer daysOverdue = 0;

    @Column(columnDefinition = "TEXT")
    private String notes;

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

    public enum ScheduleStatus {
        PENDING("pending"),
        PARTIAL("partial"),
        PAID("paid"),
        OVERDUE("overdue"),
        FOLLOW_UP_SCHEDULED("follow_up_scheduled");

        private final String databaseValue;

        ScheduleStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static ScheduleStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (ScheduleStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown schedule status: " + databaseValue);
        }
    }
}
