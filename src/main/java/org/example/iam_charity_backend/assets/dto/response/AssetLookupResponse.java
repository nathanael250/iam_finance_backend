package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssetLookupResponse {
    private Long id;
    private String name;
    private String description;
    private Boolean active;
}
