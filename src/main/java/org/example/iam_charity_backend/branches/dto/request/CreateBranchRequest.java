package org.example.iam_charity_backend.branches.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.branches.entity.Branch.BranchStatus;

@Getter
@Setter
public class CreateBranchRequest {

    private String name;
    private String code;
    private String phone;
    private String email;
    private String address;
    private String managerName;
    private BranchStatus status;
}
