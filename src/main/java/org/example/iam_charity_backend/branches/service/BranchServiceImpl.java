package org.example.iam_charity_backend.branches.service;

import org.example.iam_charity_backend.branches.dto.request.CreateBranchRequest;
import org.example.iam_charity_backend.branches.dto.request.UpdateBranchRequest;
import org.example.iam_charity_backend.branches.dto.response.BranchResponse;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.mapper.BranchMapper;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final BranchMapper branchMapper;

    public BranchServiceImpl(BranchRepository branchRepository, BranchMapper branchMapper) {
        this.branchRepository = branchRepository;
        this.branchMapper = branchMapper;
    }

    @Override
    @Transactional
    public BranchResponse createBranch(CreateBranchRequest request) {
        validateCreateRequest(request);

        if (branchRepository.existsByCode(request.getCode())) {
            throw new BadRequestException("Branch code already exists");
        }
        if (hasText(request.getEmail()) && branchRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Branch email already exists");
        }

        Branch branch = branchMapper.toEntity(request);
        return branchMapper.toResponse(branchRepository.save(branch));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BranchResponse> getAllBranches(int page, int size) {
        Page<Branch> branches = branchRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<BranchResponse> content = branches.stream()
                .map(branchMapper::toResponse)
                .toList();
        return PageResponse.from(branches, content);
    }

    @Override
    @Transactional(readOnly = true)
    public BranchResponse getBranchById(Long id) {
        return branchMapper.toResponse(findBranchById(id));
    }

    @Override
    @Transactional
    public BranchResponse updateBranch(Long id, UpdateBranchRequest request) {
        Branch branch = findBranchById(id);
        validateUpdateRequest(id, request);

        branchMapper.updateEntity(branch, request);
        return branchMapper.toResponse(branchRepository.save(branch));
    }

    @Override
    @Transactional
    public void deleteBranch(Long id) {
        Branch branch = findBranchById(id);
        branchRepository.delete(branch);
    }

    private Branch findBranchById(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private void validateCreateRequest(CreateBranchRequest request) {
        if (request == null) {
            throw new BadRequestException("Branch request is required");
        }
        if (!hasText(request.getName())) {
            throw new BadRequestException("Branch name is required");
        }
        if (!hasText(request.getCode())) {
            throw new BadRequestException("Branch code is required");
        }
        if (!hasText(request.getAddress())) {
            throw new BadRequestException("Branch address is required");
        }
    }

    private void validateUpdateRequest(Long id, UpdateBranchRequest request) {
        if (request == null) {
            throw new BadRequestException("Branch request is required");
        }
        if (request.getName() != null && !hasText(request.getName())) {
            throw new BadRequestException("Branch name cannot be empty");
        }
        if (request.getCode() != null) {
            if (!hasText(request.getCode())) {
                throw new BadRequestException("Branch code cannot be empty");
            }
            if (branchRepository.existsByCodeAndIdNot(request.getCode(), id)) {
                throw new BadRequestException("Branch code already exists");
            }
        }
        if (request.getEmail() != null && hasText(request.getEmail())
                && branchRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new BadRequestException("Branch email already exists");
        }
        if (request.getAddress() != null && !hasText(request.getAddress())) {
            throw new BadRequestException("Branch address cannot be empty");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
