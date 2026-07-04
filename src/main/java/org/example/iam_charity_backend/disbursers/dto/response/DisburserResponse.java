package org.example.iam_charity_backend.disbursers.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.disbursers.entity.Disburser.DisburserStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisburserResponse {

    private Long id;
    private String name;
    private String phone;
    private String email;
    private String description;
    private DisburserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
