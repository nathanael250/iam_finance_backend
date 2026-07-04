package org.example.iam_charity_backend.branches.mapper;

import org.example.iam_charity_backend.branches.dto.request.CreateBranchRequest;
import org.example.iam_charity_backend.branches.dto.request.UpdateBranchRequest;
import org.example.iam_charity_backend.branches.dto.response.BranchResponse;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {

    public Branch toEntity(CreateBranchRequest request) {
        Branch branch = new Branch();
        branch.setName(request.getName());
        branch.setCode(request.getCode());
        branch.setPhone(request.getPhone());
        branch.setEmail(request.getEmail());
        branch.setAddress(request.getAddress());
        branch.setManagerName(request.getManagerName());

        if (request.getStatus() != null) {
            branch.setStatus(request.getStatus());
        }

        return branch;
    }

    public void updateEntity(Branch branch, UpdateBranchRequest request) {
        if (request.getName() != null) {
            branch.setName(request.getName());
        }
        if (request.getCode() != null) {
            branch.setCode(request.getCode());
        }
        if (request.getPhone() != null) {
            branch.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            branch.setEmail(request.getEmail());
        }
        if (request.getAddress() != null) {
            branch.setAddress(request.getAddress());
        }
        if (request.getManagerName() != null) {
            branch.setManagerName(request.getManagerName());
        }
        if (request.getStatus() != null) {
            branch.setStatus(request.getStatus());
        }
    }

    public BranchResponse toResponse(Branch branch) {
        BranchResponse response = new BranchResponse();
        response.setId(branch.getId());
        response.setName(branch.getName());
        response.setCode(branch.getCode());
        response.setPhone(branch.getPhone());
        response.setEmail(branch.getEmail());
        response.setAddress(branch.getAddress());
        response.setManagerName(branch.getManagerName());
        response.setStatus(branch.getStatus());
        response.setCreatedAt(branch.getCreatedAt());
        response.setUpdatedAt(branch.getUpdatedAt());
        return response;
    }
}
