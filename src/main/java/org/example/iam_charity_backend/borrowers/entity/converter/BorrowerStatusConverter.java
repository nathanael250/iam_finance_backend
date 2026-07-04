package org.example.iam_charity_backend.borrowers.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerStatus;

@Converter(autoApply = false)
public class BorrowerStatusConverter implements AttributeConverter<BorrowerStatus, String> {

    @Override
    public String convertToDatabaseColumn(BorrowerStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public BorrowerStatus convertToEntityAttribute(String dbData) {
        return BorrowerStatus.fromDatabaseValue(dbData);
    }
}
