package org.example.iam_charity_backend.borrower_documents.service;

import org.example.iam_charity_backend.borrower_documents.dto.request.CreateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.dto.request.UpdateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.dto.response.BorrowerDocumentResponse;
import org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument;
import org.example.iam_charity_backend.borrower_documents.mapper.BorrowerDocumentMapper;
import org.example.iam_charity_backend.borrower_documents.repository.BorrowerDocumentRepository;
import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.example.iam_charity_backend.borrowers.repository.BorrowerRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.document_types.entity.DocumentType;
import org.example.iam_charity_backend.document_types.repository.DocumentTypeRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowerDocumentServiceImpl implements BorrowerDocumentService {

    private final BorrowerDocumentRepository borrowerDocumentRepository;
    private final BorrowerRepository borrowerRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final UserRepository userRepository;
    private final BorrowerDocumentMapper borrowerDocumentMapper;

    public BorrowerDocumentServiceImpl(
            BorrowerDocumentRepository borrowerDocumentRepository,
            BorrowerRepository borrowerRepository,
            DocumentTypeRepository documentTypeRepository,
            UserRepository userRepository,
            BorrowerDocumentMapper borrowerDocumentMapper
    ) {
        this.borrowerDocumentRepository = borrowerDocumentRepository;
        this.borrowerRepository = borrowerRepository;
        this.documentTypeRepository = documentTypeRepository;
        this.userRepository = userRepository;
        this.borrowerDocumentMapper = borrowerDocumentMapper;
    }

    @Override
    @Transactional
    public BorrowerDocumentResponse createBorrowerDocument(CreateBorrowerDocumentRequest request) {
        validateCreateRequest(request);

        BorrowerDocument document = new BorrowerDocument();
        document.setBorrower(findBorrowerById(request.getBorrowerId()));
        document.setDocumentType(findDocumentTypeById(request.getDocumentTypeId()));
        document.setDocumentName(request.getDocumentName());
        document.setFilePath(request.getFilePath());
        document.setIssueDate(request.getIssueDate());
        document.setExpiryDate(request.getExpiryDate());
        document.setUploadedBy(findUserById(request.getUploadedById()));
        if (request.getStatus() != null) {
            document.setStatus(request.getStatus());
        }

        return borrowerDocumentMapper.toResponse(borrowerDocumentRepository.save(document));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BorrowerDocumentResponse> getAllBorrowerDocuments(int page, int size) {
        Page<BorrowerDocument> documents = borrowerDocumentRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<BorrowerDocumentResponse> content = documents.stream()
                .map(borrowerDocumentMapper::toResponse)
                .toList();
        return PageResponse.from(documents, content);
    }

    @Override
    @Transactional(readOnly = true)
    public BorrowerDocumentResponse getBorrowerDocumentById(Long id) {
        return borrowerDocumentMapper.toResponse(findBorrowerDocumentById(id));
    }

    @Override
    @Transactional
    public BorrowerDocumentResponse updateBorrowerDocument(Long id, UpdateBorrowerDocumentRequest request) {
        BorrowerDocument document = findBorrowerDocumentById(id);
        validateUpdateRequest(request);

        if (request.getBorrowerId() != null) {
            document.setBorrower(findBorrowerById(request.getBorrowerId()));
        }
        if (request.getDocumentTypeId() != null) {
            document.setDocumentType(findDocumentTypeById(request.getDocumentTypeId()));
        }
        if (request.getDocumentName() != null) {
            document.setDocumentName(request.getDocumentName());
        }
        if (request.getFilePath() != null) {
            document.setFilePath(request.getFilePath());
        }
        if (request.getIssueDate() != null) {
            document.setIssueDate(request.getIssueDate());
        }
        if (request.getExpiryDate() != null) {
            document.setExpiryDate(request.getExpiryDate());
        }
        if (request.getUploadedById() != null) {
            document.setUploadedBy(findUserById(request.getUploadedById()));
        }
        if (request.getStatus() != null) {
            document.setStatus(request.getStatus());
        }

        return borrowerDocumentMapper.toResponse(borrowerDocumentRepository.save(document));
    }

    @Override
    @Transactional
    public void deleteBorrowerDocument(Long id) {
        borrowerDocumentRepository.delete(findBorrowerDocumentById(id));
    }

    private BorrowerDocument findBorrowerDocumentById(Long id) {
        return borrowerDocumentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower document not found"));
    }

    private Borrower findBorrowerById(Long borrowerId) {
        if (borrowerId == null) {
            throw new BadRequestException("Borrower is required");
        }
        return borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));
    }

    private DocumentType findDocumentTypeById(Long documentTypeId) {
        if (documentTypeId == null) {
            throw new BadRequestException("Document type is required");
        }
        return documentTypeRepository.findById(documentTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found"));
    }

    private User findUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validateCreateRequest(CreateBorrowerDocumentRequest request) {
        if (request == null) {
            throw new BadRequestException("Borrower document request is required");
        }
        if (!hasText(request.getDocumentName())) {
            throw new BadRequestException("Document name is required");
        }
        if (!hasText(request.getFilePath())) {
            throw new BadRequestException("Document file path is required");
        }
    }

    private void validateUpdateRequest(UpdateBorrowerDocumentRequest request) {
        if (request == null) {
            throw new BadRequestException("Borrower document request is required");
        }
        if (request.getDocumentName() != null && !hasText(request.getDocumentName())) {
            throw new BadRequestException("Document name cannot be empty");
        }
        if (request.getFilePath() != null && !hasText(request.getFilePath())) {
            throw new BadRequestException("Document file path cannot be empty");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
