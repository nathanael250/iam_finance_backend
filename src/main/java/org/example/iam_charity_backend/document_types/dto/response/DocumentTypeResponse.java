package org.example.iam_charity_backend.document_types.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.document_types.entity.DocumentType.DocumentTypeStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class DocumentTypeResponse {

    private Long id;
    private String name;
    private String description;
    private DocumentTypeStatus status;
    private LocalDateTime createdAt;
}
