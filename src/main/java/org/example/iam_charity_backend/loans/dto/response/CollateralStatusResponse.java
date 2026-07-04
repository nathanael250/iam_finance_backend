package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CollateralStatusResponse {

    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
}
