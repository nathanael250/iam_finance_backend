package org.example.iam_charity_backend.loan_products.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.FeeType;

@Converter(autoApply = false)
public class FeeTypeConverter implements AttributeConverter<FeeType, String> {

    @Override
    public String convertToDatabaseColumn(FeeType attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public FeeType convertToEntityAttribute(String dbData) {
        return FeeType.fromDatabaseValue(dbData);
    }
}
