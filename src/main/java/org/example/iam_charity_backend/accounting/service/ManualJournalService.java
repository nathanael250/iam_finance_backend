package org.example.iam_charity_backend.accounting.service;

import org.example.iam_charity_backend.accounting.dto.request.CreateManualJournalRequest;
import org.example.iam_charity_backend.accounting.dto.response.ManualJournalResponse;
import org.example.iam_charity_backend.common.response.PageResponse;

import java.time.LocalDate;

public interface ManualJournalService {
    ManualJournalResponse createManualJournal(CreateManualJournalRequest request);

    PageResponse<ManualJournalResponse> getManualJournals(LocalDate fromDate, LocalDate toDate, String reference, int page, int size);

    ManualJournalResponse getManualJournal(Long id);
}
