package org.example.iam_charity_backend.borrowers.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerGender;

@Converter(autoApply = false)
public class BorrowerGenderConverter implements AttributeConverter<BorrowerGender, String> {

    @Override
    public String convertToDatabaseColumn(BorrowerGender attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public BorrowerGender convertToEntityAttribute(String dbData) {
        return BorrowerGender.fromDatabaseValue(dbData);
    }
}
