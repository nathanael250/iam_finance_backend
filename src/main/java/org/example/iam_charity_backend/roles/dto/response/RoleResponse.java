package org.example.iam_charity_backend.roles.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RoleResponse {

    private Long id;
    private String name;
    private String description;
    private Boolean systemRole;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
