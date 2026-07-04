package org.example.iam_charity_backend.borrower_groups.entity;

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
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrower_groups.entity.converter.BorrowerGroupStatusConverter;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.users.entity.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "borrower_groups",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_borrower_groups_group_code", columnNames = "group_code")
        }
)
public class BorrowerGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Column(nullable = false, length = 50)
    private String groupCode;

    @Column(nullable = false, length = 200)
    private String groupName;

    @Column(length = 20)
    private String meetingDay;

    @Column(length = 30)
    private String phone;

    @Column(columnDefinition = "TEXT")
    private String address;

    private LocalDate formationDate;

    @Convert(converter = BorrowerGroupStatusConverter.class)
    @Column(nullable = false, length = 20)
    private BorrowerGroupStatus status = BorrowerGroupStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum BorrowerGroupStatus {
        ACTIVE("active"),
        INACTIVE("inactive");

        private final String databaseValue;

        BorrowerGroupStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static BorrowerGroupStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (BorrowerGroupStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown borrower group status: " + databaseValue);
        }
    }
}
