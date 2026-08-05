package org.example.iam_charity_backend.borrowers.service;

import org.example.iam_charity_backend.borrowers.dto.request.CreateBorrowerRequest;
import org.example.iam_charity_backend.borrowers.dto.request.UpdateBorrowerRequest;
import org.example.iam_charity_backend.borrowers.dto.response.BorrowerResponse;
import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.example.iam_charity_backend.borrowers.mapper.BorrowerMapper;
import org.example.iam_charity_backend.borrowers.repository.BorrowerRepository;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer;
import org.example.iam_charity_backend.loan_officers.repository.LoanOfficerRepository;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceService;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowerServiceImpl implements BorrowerService {

    private final BorrowerRepository borrowerRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final LoanOfficerRepository loanOfficerRepository;
    private final BorrowerMapper borrowerMapper;
    private final NumberSequenceService numberSequenceService;

    public BorrowerServiceImpl(
            BorrowerRepository borrowerRepository,
            BranchRepository branchRepository,
            UserRepository userRepository,
            LoanOfficerRepository loanOfficerRepository,
            BorrowerMapper borrowerMapper,
            NumberSequenceService numberSequenceService
    ) {
        this.borrowerRepository = borrowerRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.loanOfficerRepository = loanOfficerRepository;
        this.borrowerMapper = borrowerMapper;
        this.numberSequenceService = numberSequenceService;
    }

    @Override
    @Transactional
    public BorrowerResponse createBorrower(CreateBorrowerRequest request) {
        validateCreateRequest(request);

        String clientNumber = request.getClientNumber();
        if (!hasText(clientNumber)) {
            clientNumber = generateUniqueClientNumber();
        } else if (borrowerRepository.existsByClientNumber(clientNumber)) {
            throw new BadRequestException("Borrower client number already exists");
        }

        Borrower borrower = new Borrower();
        borrower.setBranch(findBranchById(request.getBranchId()));
        borrower.setClientNumber(clientNumber);
        borrower.setTitle(request.getTitle());
        borrower.setFirstName(request.getFirstName());
        borrower.setMiddleName(request.getMiddleName());
        borrower.setLastName(request.getLastName());
        borrower.setBorrowerPhoto(request.getBorrowerPhoto());
        borrower.setGender(request.getGender());
        borrower.setMaritalStatus(request.getMaritalStatus());
        borrower.setDateOfBirth(request.getDateOfBirth());
        borrower.setIdentificationNumber(request.getIdentificationNumber());
        borrower.setMobile(request.getMobile());
        borrower.setTelephone(request.getTelephone());
        borrower.setEmail(request.getEmail());
        borrower.setAddress(request.getAddress());
        borrower.setCity(request.getCity());
        borrower.setProvinceState(request.getProvinceState());
        if (hasText(request.getCountry())) {
            borrower.setCountry(request.getCountry());
        }
        borrower.setZipcode(request.getZipcode());
        borrower.setBusinessName(request.getBusinessName());
        borrower.setWorkingStatus(request.getWorkingStatus());
        borrower.setOccupation(request.getOccupation());
        borrower.setMonthlyIncome(request.getMonthlyIncome());
        borrower.setEmployerName(request.getEmployerName());
        borrower.setEmployerAddress(request.getEmployerAddress());
        borrower.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            borrower.setStatus(request.getStatus());
        }
        borrower.setAssignedOfficer(findLoanOfficerById(request.getAssignedOfficerId()));
        borrower.setCreatedBy(findUserById(request.getCreatedById()));

        return borrowerMapper.toResponse(borrowerRepository.save(borrower));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BorrowerResponse> getAllBorrowers(int page, int size) {
        Page<Borrower> borrowers = borrowerRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<BorrowerResponse> content = borrowers.stream()
                .map(borrowerMapper::toResponse)
                .toList();
        return PageResponse.from(borrowers, content);
    }

    @Override
    @Transactional(readOnly = true)
    public BorrowerResponse getBorrowerById(Long id) {
        return borrowerMapper.toResponse(findBorrowerById(id));
    }

    @Override
    @Transactional
    public BorrowerResponse updateBorrower(Long id, UpdateBorrowerRequest request) {
        Borrower borrower = findBorrowerById(id);
        validateUpdateRequest(id, request);

        if (request.getBranchId() != null) {
            borrower.setBranch(findBranchById(request.getBranchId()));
        }
        if (request.getClientNumber() != null) {
            borrower.setClientNumber(request.getClientNumber());
        }
        if (request.getTitle() != null) {
            borrower.setTitle(request.getTitle());
        }
        if (request.getFirstName() != null) {
            borrower.setFirstName(request.getFirstName());
        }
        if (request.getMiddleName() != null) {
            borrower.setMiddleName(request.getMiddleName());
        }
        if (request.getLastName() != null) {
            borrower.setLastName(request.getLastName());
        }
        if (request.getBorrowerPhoto() != null) {
            borrower.setBorrowerPhoto(request.getBorrowerPhoto());
        }
        if (request.getGender() != null) {
            borrower.setGender(request.getGender());
        }
        if (request.getMaritalStatus() != null) {
            borrower.setMaritalStatus(request.getMaritalStatus());
        }
        if (request.getDateOfBirth() != null) {
            borrower.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getIdentificationNumber() != null) {
            borrower.setIdentificationNumber(request.getIdentificationNumber());
        }
        if (request.getMobile() != null) {
            borrower.setMobile(request.getMobile());
        }
        if (request.getTelephone() != null) {
            borrower.setTelephone(request.getTelephone());
        }
        if (request.getEmail() != null) {
            borrower.setEmail(request.getEmail());
        }
        if (request.getAddress() != null) {
            borrower.setAddress(request.getAddress());
        }
        if (request.getCity() != null) {
            borrower.setCity(request.getCity());
        }
        if (request.getProvinceState() != null) {
            borrower.setProvinceState(request.getProvinceState());
        }
        if (request.getCountry() != null) {
            borrower.setCountry(request.getCountry());
        }
        if (request.getZipcode() != null) {
            borrower.setZipcode(request.getZipcode());
        }
        if (request.getBusinessName() != null) {
            borrower.setBusinessName(request.getBusinessName());
        }
        if (request.getWorkingStatus() != null) {
            borrower.setWorkingStatus(request.getWorkingStatus());
        }
        if (request.getOccupation() != null) {
            borrower.setOccupation(request.getOccupation());
        }
        if (request.getMonthlyIncome() != null) {
            borrower.setMonthlyIncome(request.getMonthlyIncome());
        }
        if (request.getEmployerName() != null) {
            borrower.setEmployerName(request.getEmployerName());
        }
        if (request.getEmployerAddress() != null) {
            borrower.setEmployerAddress(request.getEmployerAddress());
        }
        if (request.getDescription() != null) {
            borrower.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            borrower.setStatus(request.getStatus());
        }
        if (request.getAssignedOfficerId() != null) {
            borrower.setAssignedOfficer(findLoanOfficerById(request.getAssignedOfficerId()));
        }
        if (request.getCreatedById() != null) {
            borrower.setCreatedBy(findUserById(request.getCreatedById()));
        }

        return borrowerMapper.toResponse(borrowerRepository.save(borrower));
    }

    @Override
    @Transactional
    public void deleteBorrower(Long id) {
        borrowerRepository.delete(findBorrowerById(id));
    }

    private Borrower findBorrowerById(Long id) {
        return borrowerRepository.findById(id)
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

    private LoanOfficer findLoanOfficerById(Long loanOfficerId) {
        if (loanOfficerId == null) {
            return null;
        }
        return loanOfficerRepository.findById(loanOfficerId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan officer not found"));
    }

    private void validateCreateRequest(CreateBorrowerRequest request) {
        if (request == null) {
            throw new BadRequestException("Borrower request is required");
        }
        if (!hasText(request.getFirstName())) {
            throw new BadRequestException("Borrower first name is required");
        }
        if (!hasText(request.getLastName())) {
            throw new BadRequestException("Borrower last name is required");
        }
        if (request.getGender() == null) {
            throw new BadRequestException("Borrower gender is required");
        }
        if (!hasText(request.getMobile())) {
            throw new BadRequestException("Borrower mobile is required");
        }
    }

    private void validateUpdateRequest(Long id, UpdateBorrowerRequest request) {
        if (request == null) {
            throw new BadRequestException("Borrower request is required");
        }
        if (request.getClientNumber() != null) {
            if (!hasText(request.getClientNumber())) {
                throw new BadRequestException("Borrower client number cannot be empty");
            }
            if (borrowerRepository.existsByClientNumberAndIdNot(request.getClientNumber(), id)) {
                throw new BadRequestException("Borrower client number already exists");
            }
        }
        if (request.getFirstName() != null && !hasText(request.getFirstName())) {
            throw new BadRequestException("Borrower first name cannot be empty");
        }
        if (request.getLastName() != null && !hasText(request.getLastName())) {
            throw new BadRequestException("Borrower last name cannot be empty");
        }
        if (request.getMobile() != null && !hasText(request.getMobile())) {
            throw new BadRequestException("Borrower mobile cannot be empty");
        }
    }

    private String generateUniqueClientNumber() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String clientNumber = numberSequenceService.generate(
                    NumberSequenceService.BORROWER_SEQUENCE,
                    null,
                    null
            );
            if (!borrowerRepository.existsByClientNumber(clientNumber)) {
                return clientNumber;
            }
        }
        throw new BadRequestException("Unable to generate a unique client number");
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
