package org.example.iam_charity_backend.number_sequences.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NumberSequencePreviewResponse {

    private String sequenceName;
    private Long branchId;
    private String pattern;
    private String nextNumber;
    private Long nextValue;
}
