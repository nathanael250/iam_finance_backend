package org.example.iam_charity_backend.borrowers.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerTitle;

@Converter(autoApply = false)
public class BorrowerTitleConverter implements AttributeConverter<BorrowerTitle, String> {

    @Override
    public String convertToDatabaseColumn(BorrowerTitle attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public BorrowerTitle convertToEntityAttribute(String dbData) {
        return BorrowerTitle.fromDatabaseValue(dbData);
    }
}
