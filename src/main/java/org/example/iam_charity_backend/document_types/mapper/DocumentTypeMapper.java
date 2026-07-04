package org.example.iam_charity_backend.document_types.mapper;

import org.example.iam_charity_backend.document_types.dto.response.DocumentTypeResponse;
import org.example.iam_charity_backend.document_types.entity.DocumentType;
import org.springframework.stereotype.Component;

@Component
public class DocumentTypeMapper {

    public DocumentTypeResponse toResponse(DocumentType documentType) {
        DocumentTypeResponse response = new DocumentTypeResponse();
        response.setId(documentType.getId());
        response.setName(documentType.getName());
        response.setDescription(documentType.getDescription());
        response.setStatus(documentType.getStatus());
        response.setCreatedAt(documentType.getCreatedAt());
        return response;
    }
}
