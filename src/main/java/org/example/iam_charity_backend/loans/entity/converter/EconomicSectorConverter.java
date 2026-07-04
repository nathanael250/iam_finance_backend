package org.example.iam_charity_backend.loans.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loans.entity.Loan.EconomicSector;

@Converter(autoApply = false)
public class EconomicSectorConverter implements AttributeConverter<EconomicSector, String> {

    @Override
    public String convertToDatabaseColumn(EconomicSector attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public EconomicSector convertToEntityAttribute(String dbData) {
        return EconomicSector.fromDatabaseValue(dbData);
    }
}
