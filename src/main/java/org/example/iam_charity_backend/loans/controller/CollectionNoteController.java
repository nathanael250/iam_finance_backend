package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateCollectionNoteRequest;
import org.example.iam_charity_backend.loans.dto.response.CollectionNoteResponse;
import org.example.iam_charity_backend.loans.service.CollectionNoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loan-comments")
public class CollectionNoteController {

    private final CollectionNoteService collectionNoteService;

    public CollectionNoteController(CollectionNoteService collectionNoteService) {
        this.collectionNoteService = collectionNoteService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CollectionNoteResponse>> createNote(
            @RequestBody CreateCollectionNoteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment added successfully", collectionNoteService.createNote(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CollectionNoteResponse>>> getNotesByLoanId(
            @RequestParam Long loanId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Comments retrieved successfully", collectionNoteService.getNotesByLoanId(loanId, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CollectionNoteResponse>> getNoteById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Comment retrieved successfully", collectionNoteService.getNoteById(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNote(@PathVariable Long id) {
        collectionNoteService.deleteNote(id);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully", null));
    }
}
