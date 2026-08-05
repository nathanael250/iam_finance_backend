package org.example.iam_charity_backend.account_types.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AccountTypeResponse {
    private Long id;
    private String name;
    private String description;
    private Long groupId;
    private String groupName;
    private LocalDateTime createdAt;
}
