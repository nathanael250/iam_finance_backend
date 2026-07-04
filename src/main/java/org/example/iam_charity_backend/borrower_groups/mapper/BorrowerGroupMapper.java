package org.example.iam_charity_backend.borrower_groups.mapper;

import org.example.iam_charity_backend.borrower_groups.dto.response.BorrowerGroupMemberResponse;
import org.example.iam_charity_backend.borrower_groups.dto.response.BorrowerGroupResponse;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroup;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember;
import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.springframework.stereotype.Component;

@Component
public class BorrowerGroupMapper {

    public BorrowerGroupResponse toResponse(BorrowerGroup borrowerGroup) {
        BorrowerGroupResponse response = new BorrowerGroupResponse();
        response.setId(borrowerGroup.getId());
        response.setBranchId(borrowerGroup.getBranch().getId());
        response.setBranchName(borrowerGroup.getBranch().getName());
        response.setGroupCode(borrowerGroup.getGroupCode());
        response.setGroupName(borrowerGroup.getGroupName());
        response.setMeetingDay(borrowerGroup.getMeetingDay());
        response.setPhone(borrowerGroup.getPhone());
        response.setAddress(borrowerGroup.getAddress());
        response.setFormationDate(borrowerGroup.getFormationDate());
        response.setStatus(borrowerGroup.getStatus());
        if (borrowerGroup.getCreatedBy() != null) {
            response.setCreatedById(borrowerGroup.getCreatedBy().getId());
            response.setCreatedByName(borrowerGroup.getCreatedBy().getName());
        }
        response.setCreatedAt(borrowerGroup.getCreatedAt());
        return response;
    }

    public BorrowerGroupMemberResponse toMemberResponse(BorrowerGroupMember member) {
        Borrower borrower = member.getBorrower();
        BorrowerGroupMemberResponse response = new BorrowerGroupMemberResponse();
        response.setId(member.getId());
        response.setBorrowerGroupId(member.getBorrowerGroup().getId());
        response.setBorrowerGroupName(member.getBorrowerGroup().getGroupName());
        response.setBorrowerId(borrower.getId());
        response.setBorrowerName(borrower.getFirstName() + " " + borrower.getLastName());
        response.setRole(member.getRole());
        response.setJoinedAt(member.getJoinedAt());
        response.setStatus(member.getStatus());
        response.setCreatedAt(member.getCreatedAt());
        return response;
    }
}
