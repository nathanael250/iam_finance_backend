package org.example.iam_charity_backend.disbursers.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.disbursers.entity.Disburser.DisburserStatus;

@Converter
public class DisburserStatusConverter implements AttributeConverter<DisburserStatus, String> {

    @Override
    public String convertToDatabaseColumn(DisburserStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public DisburserStatus convertToEntityAttribute(String dbData) {
        return DisburserStatus.fromDatabaseValue(dbData);
    }
}
