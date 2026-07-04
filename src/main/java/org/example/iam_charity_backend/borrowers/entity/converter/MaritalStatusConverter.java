package org.example.iam_charity_backend.borrowers.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrowers.entity.Borrower.MaritalStatus;

@Converter(autoApply = false)
public class MaritalStatusConverter implements AttributeConverter<MaritalStatus, String> {

    @Override
    public String convertToDatabaseColumn(MaritalStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public MaritalStatus convertToEntityAttribute(String dbData) {
        return MaritalStatus.fromDatabaseValue(dbData);
    }
}
