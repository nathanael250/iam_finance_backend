package org.example.iam_charity_backend.borrower_documents.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument.BorrowerDocumentStatus;

@Converter(autoApply = false)
public class BorrowerDocumentStatusConverter implements AttributeConverter<BorrowerDocumentStatus, String> {

    @Override
    public String convertToDatabaseColumn(BorrowerDocumentStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public BorrowerDocumentStatus convertToEntityAttribute(String dbData) {
        return BorrowerDocumentStatus.fromDatabaseValue(dbData);
    }
}
