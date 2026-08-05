package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssetTypeRequest {
    private String name;
    private String description;
    private Boolean active;
}
