package org.example.iam_charity_backend.borrower_groups.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroup.BorrowerGroupStatus;

@Converter(autoApply = false)
public class BorrowerGroupStatusConverter implements AttributeConverter<BorrowerGroupStatus, String> {

    @Override
    public String convertToDatabaseColumn(BorrowerGroupStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public BorrowerGroupStatus convertToEntityAttribute(String dbData) {
        return BorrowerGroupStatus.fromDatabaseValue(dbData);
    }
}
