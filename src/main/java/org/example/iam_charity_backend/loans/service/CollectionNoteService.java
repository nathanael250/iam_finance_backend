package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateCollectionNoteRequest;
import org.example.iam_charity_backend.loans.dto.response.CollectionNoteResponse;

public interface CollectionNoteService {

    CollectionNoteResponse createNote(CreateCollectionNoteRequest request);

    PageResponse<CollectionNoteResponse> getNotesByLoanId(Long loanId, int page, int size);

    CollectionNoteResponse getNoteById(Long id);

    void deleteNote(Long id);
}
