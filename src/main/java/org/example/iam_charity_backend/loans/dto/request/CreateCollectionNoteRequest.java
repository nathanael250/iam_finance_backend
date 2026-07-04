package org.example.iam_charity_backend.loans.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CreateCollectionNoteRequest {

    private Long loanId;
    private String note;
    private LocalDate followUpDate;
    private Long createdById;
}
