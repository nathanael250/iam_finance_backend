package org.example.iam_charity_backend.number_sequences.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.number_sequences.entity.NumberSequence.ResetPeriod;

@Getter
@Setter
public class UpdateNumberSequenceRequest {

    private String sequenceName;
    private String pattern;
    private Long currentValue;
    private Integer incrementBy;
    private ResetPeriod resetPeriod;
    private Long branchId;
    private Boolean active;
}
