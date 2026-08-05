package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ManualJournalResponse {
    private Long id;
    private LocalDate journalDate;
    private String reference;
    private String description;
    private Long createdById;
    private String createdByName;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private LocalDateTime createdAt;
    private List<ManualJournalLineResponse> lines;
}
