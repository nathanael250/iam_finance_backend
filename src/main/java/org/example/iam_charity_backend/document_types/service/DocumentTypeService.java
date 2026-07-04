package org.example.iam_charity_backend.document_types.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.document_types.dto.request.CreateDocumentTypeRequest;
import org.example.iam_charity_backend.document_types.dto.request.UpdateDocumentTypeRequest;
import org.example.iam_charity_backend.document_types.dto.response.DocumentTypeResponse;

public interface DocumentTypeService {

    DocumentTypeResponse createDocumentType(CreateDocumentTypeRequest request);

    PageResponse<DocumentTypeResponse> getAllDocumentTypes(int page, int size);

    DocumentTypeResponse getDocumentTypeById(Long id);

    DocumentTypeResponse updateDocumentType(Long id, UpdateDocumentTypeRequest request);

    void deleteDocumentType(Long id);
}
