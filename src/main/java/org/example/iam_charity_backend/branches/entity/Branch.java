package org.example.iam_charity_backend.branches.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.branches.entity.converter.BranchStatusConverter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "branches",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_branches_code", columnNames = "code"),
                @UniqueConstraint(name = "uk_branches_email", columnNames = "email")
        }
)
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 30)
    private String code;

    @Column(length = 30)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String address;

    @Column(length = 100)
    private String managerName;

    @Convert(converter = BranchStatusConverter.class)
    @Column(nullable = false, length = 20)
    private BranchStatus status = BranchStatus.ACTIVE;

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

    public enum BranchStatus {
        ACTIVE("active"),
        INACTIVE("inactive");

        private final String databaseValue;

        BranchStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static BranchStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (BranchStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown branch status: " + databaseValue);
        }
    }
}
