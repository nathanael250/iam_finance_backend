package org.example.iam_charity_backend.loan_officers.service;

import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_officers.dto.request.CreateLoanOfficerRequest;
import org.example.iam_charity_backend.loan_officers.dto.request.UpdateLoanOfficerRequest;
import org.example.iam_charity_backend.loan_officers.dto.response.LoanOfficerResponse;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer;
import org.example.iam_charity_backend.loan_officers.mapper.LoanOfficerMapper;
import org.example.iam_charity_backend.loan_officers.repository.LoanOfficerRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoanOfficerServiceImpl implements LoanOfficerService {

    private final LoanOfficerRepository loanOfficerRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final LoanOfficerMapper loanOfficerMapper;

    public LoanOfficerServiceImpl(
            LoanOfficerRepository loanOfficerRepository,
            BranchRepository branchRepository,
            UserRepository userRepository,
            LoanOfficerMapper loanOfficerMapper
    ) {
        this.loanOfficerRepository = loanOfficerRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.loanOfficerMapper = loanOfficerMapper;
    }

    @Override
    @Transactional
    public LoanOfficerResponse createLoanOfficer(CreateLoanOfficerRequest request) {
        validateRequest(request);

        LoanOfficer loanOfficer = new LoanOfficer();
        loanOfficer.setUser(findUserById(request.getUserId()));
        loanOfficer.setBranch(findBranchById(request.getBranchId()));
        loanOfficer.setFirstName(request.getFirstName());
        loanOfficer.setLastName(request.getLastName());
        loanOfficer.setPhone(request.getPhone());
        if (request.getStatus() != null) {
            loanOfficer.setStatus(request.getStatus());
        }

        return loanOfficerMapper.toResponse(loanOfficerRepository.save(loanOfficer));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanOfficerResponse> getAllLoanOfficers(int page, int size) {
        Page<LoanOfficer> loanOfficers = loanOfficerRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<LoanOfficerResponse> content = loanOfficers.stream()
                .map(loanOfficerMapper::toResponse)
                .toList();
        return PageResponse.from(loanOfficers, content);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanOfficerResponse getLoanOfficerById(Long id) {
        return loanOfficerMapper.toResponse(findLoanOfficerById(id));
    }

    @Override
    @Transactional
    public LoanOfficerResponse updateLoanOfficer(Long id, UpdateLoanOfficerRequest request) {
        LoanOfficer loanOfficer = findLoanOfficerById(id);
        validateUpdateRequest(request);

        if (request.getUserId() != null) {
            loanOfficer.setUser(findUserById(request.getUserId()));
        }
        if (request.getBranchId() != null) {
            loanOfficer.setBranch(findBranchById(request.getBranchId()));
        }
        if (request.getFirstName() != null) {
            loanOfficer.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            loanOfficer.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            loanOfficer.setPhone(request.getPhone());
        }
        if (request.getStatus() != null) {
            loanOfficer.setStatus(request.getStatus());
        }

        return loanOfficerMapper.toResponse(loanOfficerRepository.save(loanOfficer));
    }

    @Override
    @Transactional
    public void deleteLoanOfficer(Long id) {
        loanOfficerRepository.delete(findLoanOfficerById(id));
    }

    private LoanOfficer findLoanOfficerById(Long id) {
        return loanOfficerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan officer not found"));
    }

    private Branch findBranchById(Long branchId) {
        if (branchId == null) {
            return null;
        }
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private User findUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validateRequest(CreateLoanOfficerRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan officer request is required");
        }
        if (!hasText(request.getFirstName())) {
            throw new BadRequestException("First name is required");
        }
        if (!hasText(request.getLastName())) {
            throw new BadRequestException("Last name is required");
        }
    }

    private void validateUpdateRequest(UpdateLoanOfficerRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan officer request is required");
        }
        if (request.getFirstName() != null && !hasText(request.getFirstName())) {
            throw new BadRequestException("First name cannot be empty");
        }
        if (request.getLastName() != null && !hasText(request.getLastName())) {
            throw new BadRequestException("Last name cannot be empty");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
