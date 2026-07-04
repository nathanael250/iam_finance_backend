package org.example.iam_charity_backend.borrower_groups.service;

import org.example.iam_charity_backend.borrower_groups.dto.request.AddBorrowerGroupMemberRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.CreateBorrowerGroupRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.UpdateBorrowerGroupMemberRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.UpdateBorrowerGroupRequest;
import org.example.iam_charity_backend.borrower_groups.dto.response.BorrowerGroupMemberResponse;
import org.example.iam_charity_backend.borrower_groups.dto.response.BorrowerGroupResponse;
import org.example.iam_charity_backend.common.response.PageResponse;

public interface BorrowerGroupService {

    BorrowerGroupResponse createBorrowerGroup(CreateBorrowerGroupRequest request);

    PageResponse<BorrowerGroupResponse> getAllBorrowerGroups(int page, int size);

    BorrowerGroupResponse getBorrowerGroupById(Long id);

    BorrowerGroupResponse updateBorrowerGroup(Long id, UpdateBorrowerGroupRequest request);

    void deleteBorrowerGroup(Long id);

    BorrowerGroupMemberResponse addMember(Long borrowerGroupId, AddBorrowerGroupMemberRequest request);

    PageResponse<BorrowerGroupMemberResponse> getAllMembers(int page, int size);

    BorrowerGroupMemberResponse getMemberById(Long id);

    BorrowerGroupMemberResponse updateMember(Long id, UpdateBorrowerGroupMemberRequest request);

    void deleteMember(Long id);
}
