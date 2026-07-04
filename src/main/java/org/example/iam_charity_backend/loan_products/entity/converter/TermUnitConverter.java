package org.example.iam_charity_backend.loan_products.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.TermUnit;

@Converter(autoApply = false)
public class TermUnitConverter implements AttributeConverter<TermUnit, String> {

    @Override
    public String convertToDatabaseColumn(TermUnit attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public TermUnit convertToEntityAttribute(String dbData) {
        return TermUnit.fromDatabaseValue(dbData);
    }
}
