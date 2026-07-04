package org.example.iam_charity_backend.loan_products.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;

@Converter(autoApply = false)
public class RepaymentFrequencyConverter implements AttributeConverter<RepaymentFrequency, String> {

    @Override
    public String convertToDatabaseColumn(RepaymentFrequency attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public RepaymentFrequency convertToEntityAttribute(String dbData) {
        return RepaymentFrequency.fromDatabaseValue(dbData);
    }
}
