package org.example.iam_charity_backend.loan_officers.entity;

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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.loan_officers.entity.converter.LoanOfficerStatusConverter;
import org.example.iam_charity_backend.users.entity.User;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "loan_officers")
public class LoanOfficer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(length = 30)
    private String phone;

    @Convert(converter = LoanOfficerStatusConverter.class)
    @Column(nullable = false, length = 20)
    private LoanOfficerStatus status = LoanOfficerStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public String getName() {
        return (firstName == null ? "" : firstName) + (lastName == null ? "" : " " + lastName);
    }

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

    public enum LoanOfficerStatus {
        ACTIVE("active"),
        INACTIVE("inactive");

        private final String databaseValue;

        LoanOfficerStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static LoanOfficerStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (LoanOfficerStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown loan officer status: " + databaseValue);
        }
    }
}
