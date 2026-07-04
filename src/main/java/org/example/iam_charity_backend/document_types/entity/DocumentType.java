package org.example.iam_charity_backend.document_types.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.document_types.entity.converter.DocumentTypeStatusConverter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "document_types",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_document_types_name", columnNames = "name")
        }
)
public class DocumentType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Convert(converter = DocumentTypeStatusConverter.class)
    @Column(nullable = false, length = 20)
    private DocumentTypeStatus status = DocumentTypeStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum DocumentTypeStatus {
        ACTIVE("active"),
        INACTIVE("inactive");

        private final String databaseValue;

        DocumentTypeStatus(String databaseValue) {
            this.databaseValue = databaseValue;
        }

        public String getDatabaseValue() {
            return databaseValue;
        }

        public static DocumentTypeStatus fromDatabaseValue(String databaseValue) {
            if (databaseValue == null) {
                return null;
            }
            for (DocumentTypeStatus status : values()) {
                if (status.databaseValue.equalsIgnoreCase(databaseValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown document type status: " + databaseValue);
        }
    }
}
