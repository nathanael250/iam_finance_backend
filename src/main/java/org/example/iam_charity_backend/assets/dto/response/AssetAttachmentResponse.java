package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssetAttachmentResponse {
    private Long id;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private Long uploadedById;
    private String uploadedByName;
    private LocalDateTime uploadedAt;
}
