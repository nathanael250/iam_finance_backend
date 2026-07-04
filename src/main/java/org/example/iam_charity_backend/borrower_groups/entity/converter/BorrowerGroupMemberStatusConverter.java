package org.example.iam_charity_backend.borrower_groups.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember.BorrowerGroupMemberStatus;

@Converter(autoApply = false)
public class BorrowerGroupMemberStatusConverter implements AttributeConverter<BorrowerGroupMemberStatus, String> {

    @Override
    public String convertToDatabaseColumn(BorrowerGroupMemberStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public BorrowerGroupMemberStatus convertToEntityAttribute(String dbData) {
        return BorrowerGroupMemberStatus.fromDatabaseValue(dbData);
    }
}
