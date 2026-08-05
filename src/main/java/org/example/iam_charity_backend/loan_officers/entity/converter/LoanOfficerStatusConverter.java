package org.example.iam_charity_backend.loan_officers.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer.LoanOfficerStatus;

@Converter(autoApply = false)
public class LoanOfficerStatusConverter implements AttributeConverter<LoanOfficerStatus, String> {

    @Override
    public String convertToDatabaseColumn(LoanOfficerStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public LoanOfficerStatus convertToEntityAttribute(String dbData) {
        return LoanOfficerStatus.fromDatabaseValue(dbData);
    }
}
