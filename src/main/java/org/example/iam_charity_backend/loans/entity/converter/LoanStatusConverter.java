package org.example.iam_charity_backend.loans.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;

@Converter(autoApply = false)
public class LoanStatusConverter implements AttributeConverter<LoanStatus, String> {

    @Override
    public String convertToDatabaseColumn(LoanStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public LoanStatus convertToEntityAttribute(String dbData) {
        return LoanStatus.fromDatabaseValue(dbData);
    }
}
