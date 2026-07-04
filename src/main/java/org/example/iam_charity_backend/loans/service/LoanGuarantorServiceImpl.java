package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanGuarantorRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateLoanGuarantorRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanGuarantorResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.LoanGuarantor;
import org.example.iam_charity_backend.loans.mapper.LoanGuarantorMapper;
import org.example.iam_charity_backend.loans.repository.LoanGuarantorRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoanGuarantorServiceImpl implements LoanGuarantorService {

    private final LoanGuarantorRepository loanGuarantorRepository;
    private final LoanRepository loanRepository;
    private final LoanGuarantorMapper loanGuarantorMapper;

    public LoanGuarantorServiceImpl(
            LoanGuarantorRepository loanGuarantorRepository,
            LoanRepository loanRepository,
            LoanGuarantorMapper loanGuarantorMapper
    ) {
        this.loanGuarantorRepository = loanGuarantorRepository;
        this.loanRepository = loanRepository;
        this.loanGuarantorMapper = loanGuarantorMapper;
    }

    @Override
    @Transactional
    public LoanGuarantorResponse createGuarantor(CreateLoanGuarantorRequest request) {
        validateCreateRequest(request);
        Loan loan = findLoanById(request.getLoanId());

        LoanGuarantor guarantor = new LoanGuarantor();
        guarantor.setLoan(loan);
        guarantor.setCountry(request.getCountry());
        guarantor.setFirstName(request.getFirstName());
        guarantor.setLastName(request.getLastName());
        guarantor.setNationalId(request.getNationalId());
        guarantor.setPhone(request.getPhone());
        guarantor.setEmail(request.getEmail());
        guarantor.setAddress(request.getAddress());
        guarantor.setOccupation(request.getOccupation());
        guarantor.setEmployerName(request.getEmployerName());
        guarantor.setRelationshipToBorrower(request.getRelationshipToBorrower());
        guarantor.setPhoto(request.getPhoto());
        guarantor.setDescription(request.getDescription());
        guarantor.setFile(request.getFile());

        return loanGuarantorMapper.toResponse(loanGuarantorRepository.save(guarantor));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanGuarantorResponse> getGuarantorsByLoanId(Long loanId) {
        findLoanById(loanId);
        return loanGuarantorRepository.findByLoanIdOrderByCreatedAtDesc(loanId).stream()
                .map(loanGuarantorMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanGuarantorResponse> getAllGuarantors() {
        return loanGuarantorRepository.findAll().stream()
                .map(loanGuarantorMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LoanGuarantorResponse getGuarantorById(Long id) {
        return loanGuarantorMapper.toResponse(findGuarantorById(id));
    }

    @Override
    @Transactional
    public LoanGuarantorResponse updateGuarantor(Long id, UpdateLoanGuarantorRequest request) {
        LoanGuarantor guarantor = findGuarantorById(id);
        if (request.getCountry() != null) guarantor.setCountry(request.getCountry());
        if (request.getFirstName() != null) guarantor.setFirstName(request.getFirstName());
        if (request.getLastName() != null) guarantor.setLastName(request.getLastName());
        if (request.getNationalId() != null) guarantor.setNationalId(request.getNationalId());
        if (request.getPhone() != null) guarantor.setPhone(request.getPhone());
        if (request.getEmail() != null) guarantor.setEmail(request.getEmail());
        if (request.getAddress() != null) guarantor.setAddress(request.getAddress());
        if (request.getOccupation() != null) guarantor.setOccupation(request.getOccupation());
        if (request.getEmployerName() != null) guarantor.setEmployerName(request.getEmployerName());
        if (request.getRelationshipToBorrower() != null) guarantor.setRelationshipToBorrower(request.getRelationshipToBorrower());
        if (request.getPhoto() != null) guarantor.setPhoto(request.getPhoto());
        if (request.getDescription() != null) guarantor.setDescription(request.getDescription());
        if (request.getFile() != null) guarantor.setFile(request.getFile());
        
        return loanGuarantorMapper.toResponse(loanGuarantorRepository.save(guarantor));
    }

    @Override
    @Transactional
    public void deleteGuarantor(Long id) {
        loanGuarantorRepository.delete(findGuarantorById(id));
    }

    private Loan findLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private LoanGuarantor findGuarantorById(Long id) {
        return loanGuarantorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan guarantor not found"));
    }

    private void validateCreateRequest(CreateLoanGuarantorRequest request) {
        if (request == null) throw new BadRequestException("Guarantor request is required");
        if (request.getLoanId() == null) throw new BadRequestException("Loan is required");
        if (request.getFirstName() == null || request.getFirstName().isBlank()) throw new BadRequestException("First name is required");
        if (request.getLastName() == null || request.getLastName().isBlank()) throw new BadRequestException("Last name is required");
        if (request.getPhone() == null || request.getPhone().isBlank()) throw new BadRequestException("Phone is required");
    }
}
