package org.example.iam_charity_backend.loans.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loans.entity.LoanDisbursement.DisbursementPaymentMethod;

@Converter(autoApply = false)
public class DisbursementPaymentMethodConverter implements AttributeConverter<DisbursementPaymentMethod, String> {

    @Override
    public String convertToDatabaseColumn(DisbursementPaymentMethod attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public DisbursementPaymentMethod convertToEntityAttribute(String dbData) {
        return DisbursementPaymentMethod.fromDatabaseValue(dbData);
    }
}
