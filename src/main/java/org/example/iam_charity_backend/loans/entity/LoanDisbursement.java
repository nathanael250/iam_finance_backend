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
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.loans.entity.converter.DisbursementPaymentMethodConverter;
import org.example.iam_charity_backend.users.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "loan_disbursements")
public class LoanDisbursement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "disbursement_date", nullable = false)
    private LocalDateTime disbursementDate;

    @Convert(converter = DisbursementPaymentMethodConverter.class)
    @Column(name = "payment_method", length = 20)
    private DisbursementPaymentMethod paymentMethod = DisbursementPaymentMethod.CASH;

    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_account_id")
    private ChartOfAccount sourceAccount;

    @Column(name = "accounting_journal_id")
    private Long accountingJournalId;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disbursed_by", nullable = false)
    private User disbursedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum DisbursementPaymentMethod {
        CASH("cash"),
        BANK_TRANSFER("bank_transfer"),
        MOBILE_MONEY("mobile_money"),
        CHEQUE("cheque");

        private final String databaseValue;

        DisbursementPaymentMethod(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static DisbursementPaymentMethod fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (DisbursementPaymentMethod method : values()) {
                if (method.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return method;
                }
            }
            throw new IllegalArgumentException("Unknown disbursement payment method: " + databaseValue);
        }
    }
}
