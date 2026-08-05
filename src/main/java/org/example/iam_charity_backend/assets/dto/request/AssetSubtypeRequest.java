package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssetSubtypeRequest {
    private Long assetTypeId;
    private String name;
    private String description;
    private Boolean active;
}
