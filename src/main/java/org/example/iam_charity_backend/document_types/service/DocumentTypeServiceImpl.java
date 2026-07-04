package org.example.iam_charity_backend.document_types.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.document_types.dto.request.CreateDocumentTypeRequest;
import org.example.iam_charity_backend.document_types.dto.request.UpdateDocumentTypeRequest;
import org.example.iam_charity_backend.document_types.dto.response.DocumentTypeResponse;
import org.example.iam_charity_backend.document_types.entity.DocumentType;
import org.example.iam_charity_backend.document_types.mapper.DocumentTypeMapper;
import org.example.iam_charity_backend.document_types.repository.DocumentTypeRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DocumentTypeServiceImpl implements DocumentTypeService {

    private final DocumentTypeRepository documentTypeRepository;
    private final DocumentTypeMapper documentTypeMapper;

    public DocumentTypeServiceImpl(DocumentTypeRepository documentTypeRepository, DocumentTypeMapper documentTypeMapper) {
        this.documentTypeRepository = documentTypeRepository;
        this.documentTypeMapper = documentTypeMapper;
    }

    @Override
    @Transactional
    public DocumentTypeResponse createDocumentType(CreateDocumentTypeRequest request) {
        validateCreateRequest(request);
        if (documentTypeRepository.existsByName(request.getName())) {
            throw new BadRequestException("Document type name already exists");
        }

        DocumentType documentType = new DocumentType();
        documentType.setName(request.getName());
        documentType.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            documentType.setStatus(request.getStatus());
        }

        return documentTypeMapper.toResponse(documentTypeRepository.save(documentType));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DocumentTypeResponse> getAllDocumentTypes(int page, int size) {
        Page<DocumentType> documentTypes = documentTypeRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<DocumentTypeResponse> content = documentTypes.stream()
                .map(documentTypeMapper::toResponse)
                .toList();
        return PageResponse.from(documentTypes, content);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentTypeResponse getDocumentTypeById(Long id) {
        return documentTypeMapper.toResponse(findDocumentTypeById(id));
    }

    @Override
    @Transactional
    public DocumentTypeResponse updateDocumentType(Long id, UpdateDocumentTypeRequest request) {
        DocumentType documentType = findDocumentTypeById(id);
        validateUpdateRequest(id, request);

        if (request.getName() != null) {
            documentType.setName(request.getName());
        }
        if (request.getDescription() != null) {
            documentType.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            documentType.setStatus(request.getStatus());
        }

        return documentTypeMapper.toResponse(documentTypeRepository.save(documentType));
    }

    @Override
    @Transactional
    public void deleteDocumentType(Long id) {
        documentTypeRepository.delete(findDocumentTypeById(id));
    }

    private DocumentType findDocumentTypeById(Long id) {
        return documentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found"));
    }

    private void validateCreateRequest(CreateDocumentTypeRequest request) {
        if (request == null) {
            throw new BadRequestException("Document type request is required");
        }
        if (!hasText(request.getName())) {
            throw new BadRequestException("Document type name is required");
        }
    }

    private void validateUpdateRequest(Long id, UpdateDocumentTypeRequest request) {
        if (request == null) {
            throw new BadRequestException("Document type request is required");
        }
        if (request.getName() != null) {
            if (!hasText(request.getName())) {
                throw new BadRequestException("Document type name cannot be empty");
            }
            if (documentTypeRepository.existsByNameAndIdNot(request.getName(), id)) {
                throw new BadRequestException("Document type name already exists");
            }
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
