package org.example.iam_charity_backend.number_sequences.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.number_sequences.entity.NumberSequence.ResetPeriod;

import java.time.LocalDateTime;

@Getter
@Setter
public class NumberSequenceResponse {

    private Long id;
    private String sequenceName;
    private String pattern;
    private Long currentValue;
    private Integer incrementBy;
    private ResetPeriod resetPeriod;
    private Long branchId;
    private String branchName;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
