package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateCollectionNoteRequest;
import org.example.iam_charity_backend.loans.dto.response.CollectionNoteResponse;
import org.example.iam_charity_backend.loans.entity.CollectionNote;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.mapper.LoanGuarantorMapper;
import org.example.iam_charity_backend.loans.repository.CollectionNoteRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CollectionNoteServiceImpl implements CollectionNoteService {

    private final CollectionNoteRepository collectionNoteRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final LoanGuarantorMapper loanGuarantorMapper;

    public CollectionNoteServiceImpl(
            CollectionNoteRepository collectionNoteRepository,
            LoanRepository loanRepository,
            UserRepository userRepository,
            LoanGuarantorMapper loanGuarantorMapper
    ) {
        this.collectionNoteRepository = collectionNoteRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.loanGuarantorMapper = loanGuarantorMapper;
    }

    @Override
    @Transactional
    public CollectionNoteResponse createNote(CreateCollectionNoteRequest request) {
        if (request == null) throw new BadRequestException("Note request is required");
        if (request.getLoanId() == null) throw new BadRequestException("Loan is required");
        if (request.getNote() == null || request.getNote().isBlank()) throw new BadRequestException("Note is required");
        if (request.getCreatedById() == null) throw new BadRequestException("Created by user is required");

        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        User createdBy = userRepository.findById(request.getCreatedById())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CollectionNote note = new CollectionNote();
        note.setLoan(loan);
        note.setNote(request.getNote());
        note.setFollowUpDate(request.getFollowUpDate());
        note.setCreatedBy(createdBy);

        return loanGuarantorMapper.toNoteResponse(collectionNoteRepository.save(note));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CollectionNoteResponse> getNotesByLoanId(Long loanId, int page, int size) {
        loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        Page<CollectionNote> notes = collectionNoteRepository.findByLoanIdOrderByCreatedAtDesc(
                loanId, PaginationUtils.createPageRequest(page, size)
        );
        List<CollectionNoteResponse> content = notes.stream()
                .map(loanGuarantorMapper::toNoteResponse)
                .toList();
        return PageResponse.from(notes, content);
    }

    @Override
    @Transactional(readOnly = true)
    public CollectionNoteResponse getNoteById(Long id) {
        CollectionNote note = collectionNoteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection note not found"));
        return loanGuarantorMapper.toNoteResponse(note);
    }

    @Override
    @Transactional
    public void deleteNote(Long id) {
        CollectionNote note = collectionNoteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection note not found"));
        collectionNoteRepository.delete(note);
    }
}
