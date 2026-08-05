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
import org.example.iam_charity_backend.loans.entity.converter.LoanApprovalActionConverter;
import org.example.iam_charity_backend.users.entity.User;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "loan_approval_history")
public class LoanApprovalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Convert(converter = LoanApprovalActionConverter.class)
    @Column(nullable = false, length = 30)
    private LoanApprovalAction action;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by", nullable = false)
    private User performedBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum LoanApprovalAction {
        SUBMITTED("submitted"),
        UNDER_REVIEW("under_review"),
        RETURNED("returned"),
        APPROVED("approved"),
        REJECTED("rejected");

        private final String databaseValue;

        LoanApprovalAction(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static LoanApprovalAction fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (LoanApprovalAction action : values()) {
                if (action.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return action;
                }
            }
            throw new IllegalArgumentException("Unknown loan approval action: " + databaseValue);
        }
    }
}
