package org.example.iam_charity_backend.users.service;

import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.roles.entity.Role;
import org.example.iam_charity_backend.roles.repository.RoleRepository;
import org.example.iam_charity_backend.users.dto.request.CreateUserRequest;
import org.example.iam_charity_backend.users.dto.request.UpdateUserRequest;
import org.example.iam_charity_backend.users.dto.response.UserResponse;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.mapper.UserMapper;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            BranchRepository branchRepository,
            PasswordEncoder passwordEncoder,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.branchRepository = branchRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        validateCreateRequest(request);

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("User email already exists");
        }

        User user = new User();
        user.setRole(findRoleById(request.getRoleId()));
        user.setBranch(findBranchById(request.getBranchId()));
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        Page<User> users = userRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<UserResponse> content = users.stream()
                .map(userMapper::toResponse)
                .toList();
        return PageResponse.from(users, content);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findUserById(id));
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findUserById(id);
        validateUpdateRequest(id, request);

        if (request.getRoleId() != null) {
            user.setRole(findRoleById(request.getRoleId()));
        }
        if (request.getBranchId() != null) {
            user.setBranch(findBranchById(request.getBranchId()));
        }
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findUserById(id);
        userRepository.delete(user);
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Role findRoleById(Long roleId) {
        if (roleId == null) {
            throw new BadRequestException("Role is required");
        }
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }

    private Branch findBranchById(Long branchId) {
        if (branchId == null) {
            return null;
        }
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private void validateCreateRequest(CreateUserRequest request) {
        if (request == null) {
            throw new BadRequestException("User request is required");
        }
        if (!hasText(request.getName())) {
            throw new BadRequestException("User name is required");
        }
        if (!hasText(request.getEmail())) {
            throw new BadRequestException("User email is required");
        }
        if (!hasText(request.getPassword())) {
            throw new BadRequestException("User password is required");
        }
        if (request.getPassword().length() < 8) {
            throw new BadRequestException("User password must be at least 8 characters");
        }
    }

    private void validateUpdateRequest(Long id, UpdateUserRequest request) {
        if (request == null) {
            throw new BadRequestException("User request is required");
        }
        if (request.getName() != null && !hasText(request.getName())) {
            throw new BadRequestException("User name cannot be empty");
        }
        if (request.getEmail() != null) {
            if (!hasText(request.getEmail())) {
                throw new BadRequestException("User email cannot be empty");
            }
            if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
                throw new BadRequestException("User email already exists");
            }
        }
        if (request.getPassword() != null && request.getPassword().length() < 8) {
            throw new BadRequestException("User password must be at least 8 characters");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
