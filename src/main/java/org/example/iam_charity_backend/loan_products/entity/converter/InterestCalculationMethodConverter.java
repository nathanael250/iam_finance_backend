package org.example.iam_charity_backend.loan_products.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.InterestCalculationMethod;

@Converter(autoApply = false)
public class InterestCalculationMethodConverter implements AttributeConverter<InterestCalculationMethod, String> {

    @Override
    public String convertToDatabaseColumn(InterestCalculationMethod attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public InterestCalculationMethod convertToEntityAttribute(String dbData) {
        return InterestCalculationMethod.fromDatabaseValue(dbData);
    }
}
