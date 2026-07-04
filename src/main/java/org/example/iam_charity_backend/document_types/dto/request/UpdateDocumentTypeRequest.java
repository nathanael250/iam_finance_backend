package org.example.iam_charity_backend.document_types.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.document_types.entity.DocumentType.DocumentTypeStatus;

@Getter
@Setter
public class UpdateDocumentTypeRequest {

    private String name;
    private String description;
    private DocumentTypeStatus status;
}
