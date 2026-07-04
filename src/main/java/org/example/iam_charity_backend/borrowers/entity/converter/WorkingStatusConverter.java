package org.example.iam_charity_backend.borrowers.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrowers.entity.Borrower.WorkingStatus;

@Converter(autoApply = false)
public class WorkingStatusConverter implements AttributeConverter<WorkingStatus, String> {

    @Override
    public String convertToDatabaseColumn(WorkingStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public WorkingStatus convertToEntityAttribute(String dbData) {
        return WorkingStatus.fromDatabaseValue(dbData);
    }
}
