package org.example.iam_charity_backend.number_sequences.service;

import org.example.iam_charity_backend.number_sequences.dto.request.CreateNumberSequenceRequest;
import org.example.iam_charity_backend.number_sequences.dto.request.UpdateNumberSequenceRequest;
import org.example.iam_charity_backend.number_sequences.dto.response.NumberSequencePreviewResponse;
import org.example.iam_charity_backend.number_sequences.dto.response.NumberSequenceResponse;

import java.util.List;

public interface NumberSequenceService {

    String LOAN_SEQUENCE = "LOAN";
    String RECEIPT_SEQUENCE = "RECEIPT";
    String COLLATERAL_SEQUENCE = "COLLATERAL";
    String BORROWER_SEQUENCE = "BORROWER";

    NumberSequenceResponse create(CreateNumberSequenceRequest request);

    NumberSequenceResponse update(Long id, UpdateNumberSequenceRequest request);

    void delete(Long id);

    NumberSequenceResponse findById(Long id);

    List<NumberSequenceResponse> findAll();

    NumberSequencePreviewResponse preview(String sequenceName, Long branchId, NumberSequenceContext context);

    String generate(String sequenceName, Long branchId, NumberSequenceContext context);
}
