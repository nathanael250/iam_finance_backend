package org.example.iam_charity_backend.borrower_groups.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember.BorrowerGroupMemberRole;

@Converter(autoApply = false)
public class BorrowerGroupMemberRoleConverter implements AttributeConverter<BorrowerGroupMemberRole, String> {

    @Override
    public String convertToDatabaseColumn(BorrowerGroupMemberRole attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public BorrowerGroupMemberRole convertToEntityAttribute(String dbData) {
        return BorrowerGroupMemberRole.fromDatabaseValue(dbData);
    }
}
