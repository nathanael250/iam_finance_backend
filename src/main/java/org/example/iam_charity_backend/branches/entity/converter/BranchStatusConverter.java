package org.example.iam_charity_backend.branches.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.branches.entity.Branch.BranchStatus;

@Converter
public class BranchStatusConverter implements AttributeConverter<BranchStatus, String> {

    @Override
    public String convertToDatabaseColumn(BranchStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public BranchStatus convertToEntityAttribute(String dbData) {
        return BranchStatus.fromDatabaseValue(dbData);
    }
}
