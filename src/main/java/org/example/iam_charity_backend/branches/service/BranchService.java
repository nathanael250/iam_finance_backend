package org.example.iam_charity_backend.branches.service;

import org.example.iam_charity_backend.branches.dto.request.CreateBranchRequest;
import org.example.iam_charity_backend.branches.dto.request.UpdateBranchRequest;
import org.example.iam_charity_backend.branches.dto.response.BranchResponse;
import org.example.iam_charity_backend.common.response.PageResponse;

public interface BranchService {

    BranchResponse createBranch(CreateBranchRequest request);

    PageResponse<BranchResponse> getAllBranches(int page, int size);

    BranchResponse getBranchById(Long id);

    BranchResponse updateBranch(Long id, UpdateBranchRequest request);

    void deleteBranch(Long id);
}
