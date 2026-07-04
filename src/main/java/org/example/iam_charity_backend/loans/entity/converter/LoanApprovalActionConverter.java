package org.example.iam_charity_backend.loans.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loans.entity.LoanApprovalHistory.LoanApprovalAction;

@Converter(autoApply = false)
public class LoanApprovalActionConverter implements AttributeConverter<LoanApprovalAction, String> {

    @Override
    public String convertToDatabaseColumn(LoanApprovalAction attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public LoanApprovalAction convertToEntityAttribute(String dbData) {
        return LoanApprovalAction.fromDatabaseValue(dbData);
    }
}
