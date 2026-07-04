package org.example.iam_charity_backend.borrower_groups.service;

import org.example.iam_charity_backend.borrower_groups.dto.request.AddBorrowerGroupMemberRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.CreateBorrowerGroupRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.UpdateBorrowerGroupMemberRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.UpdateBorrowerGroupRequest;
import org.example.iam_charity_backend.borrower_groups.dto.response.BorrowerGroupMemberResponse;
import org.example.iam_charity_backend.borrower_groups.dto.response.BorrowerGroupResponse;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroup;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember;
import org.example.iam_charity_backend.borrower_groups.mapper.BorrowerGroupMapper;
import org.example.iam_charity_backend.borrower_groups.repository.BorrowerGroupMemberRepository;
import org.example.iam_charity_backend.borrower_groups.repository.BorrowerGroupRepository;
import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.example.iam_charity_backend.borrowers.repository.BorrowerRepository;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowerGroupServiceImpl implements BorrowerGroupService {

    private final BorrowerGroupRepository borrowerGroupRepository;
    private final BorrowerGroupMemberRepository borrowerGroupMemberRepository;
    private final BorrowerRepository borrowerRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final BorrowerGroupMapper borrowerGroupMapper;

    public BorrowerGroupServiceImpl(
            BorrowerGroupRepository borrowerGroupRepository,
            BorrowerGroupMemberRepository borrowerGroupMemberRepository,
            BorrowerRepository borrowerRepository,
            BranchRepository branchRepository,
            UserRepository userRepository,
            BorrowerGroupMapper borrowerGroupMapper
    ) {
        this.borrowerGroupRepository = borrowerGroupRepository;
        this.borrowerGroupMemberRepository = borrowerGroupMemberRepository;
        this.borrowerRepository = borrowerRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.borrowerGroupMapper = borrowerGroupMapper;
    }

    @Override
    @Transactional
    public BorrowerGroupResponse createBorrowerGroup(CreateBorrowerGroupRequest request) {
        validateCreateGroupRequest(request);
        if (borrowerGroupRepository.existsByGroupCode(request.getGroupCode())) {
            throw new BadRequestException("Borrower group code already exists");
        }

        BorrowerGroup group = new BorrowerGroup();
        group.setBranch(findBranchById(request.getBranchId()));
        group.setGroupCode(request.getGroupCode());
        group.setGroupName(request.getGroupName());
        group.setMeetingDay(request.getMeetingDay());
        group.setPhone(request.getPhone());
        group.setAddress(request.getAddress());
        group.setFormationDate(request.getFormationDate());
        if (request.getStatus() != null) {
            group.setStatus(request.getStatus());
        }
        group.setCreatedBy(findUserById(request.getCreatedById()));

        return borrowerGroupMapper.toResponse(borrowerGroupRepository.save(group));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BorrowerGroupResponse> getAllBorrowerGroups(int page, int size) {
        Page<BorrowerGroup> groups = borrowerGroupRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<BorrowerGroupResponse> content = groups.stream()
                .map(borrowerGroupMapper::toResponse)
                .toList();
        return PageResponse.from(groups, content);
    }

    @Override
    @Transactional(readOnly = true)
    public BorrowerGroupResponse getBorrowerGroupById(Long id) {
        return borrowerGroupMapper.toResponse(findBorrowerGroupById(id));
    }

    @Override
    @Transactional
    public BorrowerGroupResponse updateBorrowerGroup(Long id, UpdateBorrowerGroupRequest request) {
        BorrowerGroup group = findBorrowerGroupById(id);
        validateUpdateGroupRequest(id, request);

        if (request.getBranchId() != null) {
            group.setBranch(findBranchById(request.getBranchId()));
        }
        if (request.getGroupCode() != null) {
            group.setGroupCode(request.getGroupCode());
        }
        if (request.getGroupName() != null) {
            group.setGroupName(request.getGroupName());
        }
        if (request.getMeetingDay() != null) {
            group.setMeetingDay(request.getMeetingDay());
        }
        if (request.getPhone() != null) {
            group.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            group.setAddress(request.getAddress());
        }
        if (request.getFormationDate() != null) {
            group.setFormationDate(request.getFormationDate());
        }
        if (request.getStatus() != null) {
            group.setStatus(request.getStatus());
        }
        if (request.getCreatedById() != null) {
            group.setCreatedBy(findUserById(request.getCreatedById()));
        }

        return borrowerGroupMapper.toResponse(borrowerGroupRepository.save(group));
    }

    @Override
    @Transactional
    public void deleteBorrowerGroup(Long id) {
        borrowerGroupRepository.delete(findBorrowerGroupById(id));
    }

    @Override
    @Transactional
    public BorrowerGroupMemberResponse addMember(Long borrowerGroupId, AddBorrowerGroupMemberRequest request) {
        validateAddMemberRequest(request);
        BorrowerGroup group = findBorrowerGroupById(borrowerGroupId);
        Borrower borrower = findBorrowerById(request.getBorrowerId());

        if (borrowerGroupMemberRepository.existsByBorrowerGroupIdAndBorrowerId(group.getId(), borrower.getId())) {
            throw new BadRequestException("Borrower already belongs to this group");
        }

        BorrowerGroupMember member = new BorrowerGroupMember();
        member.setBorrowerGroup(group);
        member.setBorrower(borrower);
        if (request.getRole() != null) {
            member.setRole(request.getRole());
        }
        member.setJoinedAt(request.getJoinedAt());
        if (request.getStatus() != null) {
            member.setStatus(request.getStatus());
        }

        return borrowerGroupMapper.toMemberResponse(borrowerGroupMemberRepository.save(member));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BorrowerGroupMemberResponse> getAllMembers(int page, int size) {
        Page<BorrowerGroupMember> members = borrowerGroupMemberRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<BorrowerGroupMemberResponse> content = members.stream()
                .map(borrowerGroupMapper::toMemberResponse)
                .toList();
        return PageResponse.from(members, content);
    }

    @Override
    @Transactional(readOnly = true)
    public BorrowerGroupMemberResponse getMemberById(Long id) {
        return borrowerGroupMapper.toMemberResponse(findMemberById(id));
    }

    @Override
    @Transactional
    public BorrowerGroupMemberResponse updateMember(Long id, UpdateBorrowerGroupMemberRequest request) {
        if (request == null) {
            throw new BadRequestException("Borrower group member request is required");
        }
        BorrowerGroupMember member = findMemberById(id);

        if (request.getRole() != null) {
            member.setRole(request.getRole());
        }
        if (request.getJoinedAt() != null) {
            member.setJoinedAt(request.getJoinedAt());
        }
        if (request.getStatus() != null) {
            member.setStatus(request.getStatus());
        }

        return borrowerGroupMapper.toMemberResponse(borrowerGroupMemberRepository.save(member));
    }

    @Override
    @Transactional
    public void deleteMember(Long id) {
        borrowerGroupMemberRepository.delete(findMemberById(id));
    }

    private BorrowerGroup findBorrowerGroupById(Long id) {
        return borrowerGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower group not found"));
    }

    private BorrowerGroupMember findMemberById(Long id) {
        return borrowerGroupMemberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower group member not found"));
    }

    private Borrower findBorrowerById(Long borrowerId) {
        if (borrowerId == null) {
            throw new BadRequestException("Borrower is required");
        }
        return borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));
    }

    private Branch findBranchById(Long branchId) {
        if (branchId == null) {
            throw new BadRequestException("Branch is required");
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

    private void validateCreateGroupRequest(CreateBorrowerGroupRequest request) {
        if (request == null) {
            throw new BadRequestException("Borrower group request is required");
        }
        if (!hasText(request.getGroupCode())) {
            throw new BadRequestException("Borrower group code is required");
        }
        if (!hasText(request.getGroupName())) {
            throw new BadRequestException("Borrower group name is required");
        }
    }

    private void validateUpdateGroupRequest(Long id, UpdateBorrowerGroupRequest request) {
        if (request == null) {
            throw new BadRequestException("Borrower group request is required");
        }
        if (request.getGroupCode() != null) {
            if (!hasText(request.getGroupCode())) {
                throw new BadRequestException("Borrower group code cannot be empty");
            }
            if (borrowerGroupRepository.existsByGroupCodeAndIdNot(request.getGroupCode(), id)) {
                throw new BadRequestException("Borrower group code already exists");
            }
        }
        if (request.getGroupName() != null && !hasText(request.getGroupName())) {
            throw new BadRequestException("Borrower group name cannot be empty");
        }
    }

    private void validateAddMemberRequest(AddBorrowerGroupMemberRequest request) {
        if (request == null) {
            throw new BadRequestException("Borrower group member request is required");
        }
        if (request.getBorrowerId() == null) {
            throw new BadRequestException("Borrower is required");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
