package org.example.iam_charity_backend.branches.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.branches.entity.Branch.BranchStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class BranchResponse {

    private Long id;
    private String name;
    private String code;
    private String phone;
    private String email;
    private String address;
    private String managerName;
    private BranchStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
