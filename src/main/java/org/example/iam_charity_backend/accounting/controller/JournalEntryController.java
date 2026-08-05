package org.example.iam_charity_backend.accounting.controller;

import org.example.iam_charity_backend.accounting.dto.request.CreateManualJournalRequest;
import org.example.iam_charity_backend.accounting.dto.response.ManualJournalResponse;
import org.example.iam_charity_backend.accounting.service.ManualJournalService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/accounting/journal-entries")
public class JournalEntryController {
    private final ManualJournalService manualJournalService;

    public JournalEntryController(ManualJournalService manualJournalService) {
        this.manualJournalService = manualJournalService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ManualJournalResponse>> createJournalEntry(@RequestBody CreateManualJournalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Journal entry created successfully",
                manualJournalService.createManualJournal(request)
        ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ManualJournalResponse>>> getJournalEntries(
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @RequestParam(required = false) String reference,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Journal entries retrieved successfully",
                manualJournalService.getManualJournals(fromDate, toDate, reference, page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ManualJournalResponse>> getJournalEntry(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Journal entry retrieved successfully",
                manualJournalService.getManualJournal(id)
        ));
    }
}
