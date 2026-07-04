package org.example.iam_charity_backend.disbursers.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.disbursers.dto.request.CreateDisburserRequest;
import org.example.iam_charity_backend.disbursers.dto.request.UpdateDisburserRequest;
import org.example.iam_charity_backend.disbursers.dto.response.DisburserResponse;

public interface DisburserService {

    DisburserResponse createDisburser(CreateDisburserRequest request);

    PageResponse<DisburserResponse> getAllDisbursers(int page, int size);

    DisburserResponse getDisburserById(Long id);

    DisburserResponse updateDisburser(Long id, UpdateDisburserRequest request);

    void deleteDisburser(Long id);
}
