package org.example.iam_charity_backend.number_sequences.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.number_sequences.entity.NumberSequence.ResetPeriod;

@Converter(autoApply = false)
public class ResetPeriodConverter implements AttributeConverter<ResetPeriod, String> {

    @Override
    public String convertToDatabaseColumn(ResetPeriod attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public ResetPeriod convertToEntityAttribute(String dbData) {
        return ResetPeriod.fromDatabaseValue(dbData);
    }
}
