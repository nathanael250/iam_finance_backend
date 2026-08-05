package org.example.iam_charity_backend.accounting.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class CreateManualJournalRequest {
    private LocalDate journalDate;
    private String reference;
    private String description;
    private Long createdById;
    private List<ManualJournalLineRequest> lines;
}
