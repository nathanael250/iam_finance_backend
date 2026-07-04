package org.example.iam_charity_backend.roles.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRoleRequest {

    private String name;
    private String description;
}
