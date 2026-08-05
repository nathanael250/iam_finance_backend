package org.example.iam_charity_backend.borrowers.entity;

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
import org.example.iam_charity_backend.borrowers.entity.converter.BorrowerGenderConverter;
import org.example.iam_charity_backend.borrowers.entity.converter.BorrowerStatusConverter;
import org.example.iam_charity_backend.borrowers.entity.converter.BorrowerTitleConverter;
import org.example.iam_charity_backend.borrowers.entity.converter.MaritalStatusConverter;
import org.example.iam_charity_backend.borrowers.entity.converter.WorkingStatusConverter;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer;
import org.example.iam_charity_backend.users.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "borrowers",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_borrowers_client_number", columnNames = "client_number")
        }
)
public class Borrower {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Column(nullable = false, length = 20)
    private String clientNumber;

    @Convert(converter = BorrowerTitleConverter.class)
    @Column(length = 20)
    private BorrowerTitle title;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(length = 100)
    private String middleName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(length = 500)
    private String borrowerPhoto;

    @Convert(converter = BorrowerGenderConverter.class)
    @Column(nullable = false, length = 20)
    private BorrowerGender gender;

    @Convert(converter = MaritalStatusConverter.class)
    @Column(length = 20)
    private MaritalStatus maritalStatus;

    private LocalDate dateOfBirth;

    @Column(name ="identification_number", length = 50)
    private String IdentificationNumber;

    @Column(nullable = false, length = 15)
    private String mobile;

    @Column(length = 15)
    private String telephone;

    @Column(length = 100)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String provinceState;

    @Column(length = 100)
    private String country = "Rwanda";

    @Column(length = 20)
    private String zipcode;

    @Column(length = 200)
    private String businessName;

    @Convert(converter = WorkingStatusConverter.class)
    @Column(length = 30)
    private WorkingStatus workingStatus;

    @Column(length = 100)
    private String occupation;

    @Column(precision = 15, scale = 2)
    private BigDecimal monthlyIncome;

    @Column(length = 200)
    private String employerName;

    @Column(columnDefinition = "TEXT")
    private String employerAddress;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Convert(converter = BorrowerStatusConverter.class)
    @Column(nullable = false, length = 30)
    private BorrowerStatus status = BorrowerStatus.PENDING_APPROVAL;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_loan_officer_id")
    private LoanOfficer assignedOfficer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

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

    public enum BorrowerTitle {
        MR("Mr"),
        MRS("Mrs"),
        MISS("Miss"),
        DR("Dr"),
        PROF("Prof"),
        CHIEF("Chief"),
        ALHAJI("Alhaji"),
        ALHAJA("Alhaja");

        private final String databaseValue;

        BorrowerTitle(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static BorrowerTitle fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (BorrowerTitle title : values()) {
                if (title.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return title;
                }
            }
            throw new IllegalArgumentException("Unknown borrower title: " + databaseValue);
        }
    }

    public enum BorrowerGender {
        MALE("male"),
        FEMALE("female"),
        OTHER("other");

        private final String databaseValue;

        BorrowerGender(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static BorrowerGender fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (BorrowerGender gender : values()) {
                if (gender.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return gender;
                }
            }
            throw new IllegalArgumentException("Unknown borrower gender: " + databaseValue);
        }
    }

    public enum MaritalStatus {
        SINGLE("single"),
        MARRIED("married"),
        DIVORCED("divorced"),
        WIDOWED("widowed"),
        SEPARATED("separated");

        private final String databaseValue;

        MaritalStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static MaritalStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (MaritalStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown marital status: " + databaseValue);
        }
    }

    public enum WorkingStatus {
        EMPLOYED("employed"),
        SELF_EMPLOYED("self_employed"),
        UNEMPLOYED("unemployed"),
        STUDENT("student"),
        RETIRED("retired");

        private final String databaseValue;

        WorkingStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static WorkingStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (WorkingStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown working status: " + databaseValue);
        }
    }

    public enum BorrowerStatus {
        ACTIVE("active"),
        INACTIVE("inactive"),
        SUSPENDED("suspended"),
        PENDING_APPROVAL("pending_approval");

        private final String databaseValue;

        BorrowerStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static BorrowerStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (BorrowerStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown borrower status: " + databaseValue);
        }
    }
}
