package org.example.iam_charity_backend.document_types.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.document_types.entity.DocumentType.DocumentTypeStatus;

@Converter(autoApply = false)
public class DocumentTypeStatusConverter implements AttributeConverter<DocumentTypeStatus, String> {

    @Override
    public String convertToDatabaseColumn(DocumentTypeStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public DocumentTypeStatus convertToEntityAttribute(String dbData) {
        return DocumentTypeStatus.fromDatabaseValue(dbData);
    }
}
