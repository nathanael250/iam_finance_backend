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
import org.example.iam_charity_backend.borrower_groups.entity.converter.BorrowerGroupMemberRoleConverter;
import org.example.iam_charity_backend.borrower_groups.entity.converter.BorrowerGroupMemberStatusConverter;
import org.example.iam_charity_backend.borrowers.entity.Borrower;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "borrower_group_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_borrower_group_members_group_borrower",
                        columnNames = {"borrower_group_id", "borrower_id"}
                )
        }
)
public class BorrowerGroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrower_group_id", nullable = false)
    private BorrowerGroup borrowerGroup;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrower_id", nullable = false)
    private Borrower borrower;

    @Convert(converter = BorrowerGroupMemberRoleConverter.class)
    @Column(nullable = false, length = 20)
    private BorrowerGroupMemberRole role = BorrowerGroupMemberRole.MEMBER;

    private LocalDate joinedAt;

    @Convert(converter = BorrowerGroupMemberStatusConverter.class)
    @Column(nullable = false, length = 20)
    private BorrowerGroupMemberStatus status = BorrowerGroupMemberStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum BorrowerGroupMemberRole {
        CHAIRPERSON("chairperson"),
        SECRETARY("secretary"),
        TREASURER("treasurer"),
        MEMBER("member");

        private final String databaseValue;

        BorrowerGroupMemberRole(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static BorrowerGroupMemberRole fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (BorrowerGroupMemberRole role : values()) {
                if (role.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return role;
                }
            }
            throw new IllegalArgumentException("Unknown borrower group member role: " + databaseValue);
        }
    }

    public enum BorrowerGroupMemberStatus {
        ACTIVE("active"),
        LEFT("left");

        private final String databaseValue;

        BorrowerGroupMemberStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static BorrowerGroupMemberStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (BorrowerGroupMemberStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown borrower group member status: " + databaseValue);
        }
    }
}
