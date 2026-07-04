package org.example.iam_charity_backend.borrowers.service;

import org.example.iam_charity_backend.borrowers.dto.request.CreateBorrowerRequest;
import org.example.iam_charity_backend.borrowers.dto.request.UpdateBorrowerRequest;
import org.example.iam_charity_backend.borrowers.dto.response.BorrowerResponse;
import org.example.iam_charity_backend.common.response.PageResponse;

public interface BorrowerService {

    BorrowerResponse createBorrower(CreateBorrowerRequest request);

    PageResponse<BorrowerResponse> getAllBorrowers(int page, int size);

    BorrowerResponse getBorrowerById(Long id);

    BorrowerResponse updateBorrower(Long id, UpdateBorrowerRequest request);

    void deleteBorrower(Long id);
}
