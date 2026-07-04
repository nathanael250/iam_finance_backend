package org.example.iam_charity_backend.loans.entity.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule.ScheduleStatus;

@Converter(autoApply = false)
public class RepaymentScheduleStatusConverter implements AttributeConverter<ScheduleStatus, String> {

    @Override
    public String convertToDatabaseColumn(ScheduleStatus attribute) {
        return attribute == null ? null : attribute.getDatabaseValue();
    }

    @Override
    public ScheduleStatus convertToEntityAttribute(String dbData) {
        return ScheduleStatus.fromDatabaseValue(dbData);
    }
}
