package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssetSubtypeResponse {
    private Long id;
    private Long assetTypeId;
    private String assetTypeName;
    private String name;
    private String description;
    private Boolean active;
    private LocalDateTime createdAt;
}
