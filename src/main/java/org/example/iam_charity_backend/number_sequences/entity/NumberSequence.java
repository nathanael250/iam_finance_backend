package org.example.iam_charity_backend.number_sequences.entity;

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
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.number_sequences.entity.converter.ResetPeriodConverter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "number_sequences",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_number_sequences_name_branch", columnNames = {"sequence_name", "branch_id"})
        }
)
public class NumberSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "sequence_name", nullable = false, length = 100)
    private String sequenceName;

    @Column(nullable = false, length = 255)
    private String pattern;

    @Column(name = "current_value", nullable = false)
    private Long currentValue;

    @Column(name = "increment_by", nullable = false)
    private Integer incrementBy = 1;

    @Convert(converter = ResetPeriodConverter.class)
    @Column(name = "reset_period", nullable = false, length = 20)
    private ResetPeriod resetPeriod = ResetPeriod.NEVER;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @Column(nullable = false)
    private Boolean active = Boolean.TRUE;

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

    public enum ResetPeriod {
        NEVER("never"),
        YEAR("year"),
        MONTH("month");

        private final String databaseValue;

        ResetPeriod(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static ResetPeriod fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (ResetPeriod resetPeriod : values()) {
                if (resetPeriod.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return resetPeriod;
                }
            }
            throw new IllegalArgumentException("Unknown reset period: " + databaseValue);
        }
    }
}
