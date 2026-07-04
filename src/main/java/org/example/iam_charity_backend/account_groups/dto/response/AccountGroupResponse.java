package org.example.iam_charity_backend.account_groups.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AccountGroupResponse {

    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
}
