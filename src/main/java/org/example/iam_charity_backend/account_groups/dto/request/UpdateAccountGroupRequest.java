package org.example.iam_charity_backend.account_groups.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAccountGroupRequest {

    private String name;
    private String description;
}
