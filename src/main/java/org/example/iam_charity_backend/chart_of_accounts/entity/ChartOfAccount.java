package org.example.iam_charity_backend.chart_of_accounts.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.account_groups.entity.AccountGroup;
import org.example.iam_charity_backend.account_types.entity.AccountType;
import org.example.iam_charity_backend.cash_flow_types.entity.CashFlowType;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "chart_of_accounts",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_chart_of_accounts_company_code", columnNames = {"company_name", "code"})
        }
)
public class ChartOfAccount {

    public static final String DEFAULT_COMPANY_NAME = "Great Company Admin";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName = DEFAULT_COMPANY_NAME;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_type", nullable = false)
    private AccountType accountType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_group_id", nullable = false)
    private AccountGroup accountGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ChartOfAccount parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_flow_type_id")
    private CashFlowType cashFlowType;

    @Column(name = "bring_forward", nullable = false)
    private Boolean bringForward = Boolean.TRUE;

    @Column(nullable = false, length = 50)
    private String ledger = "View";

    @Column(name = "locked", nullable = false)
    private Boolean locked = Boolean.FALSE;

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
