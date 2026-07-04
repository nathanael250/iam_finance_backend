package org.example.iam_charity_backend.borrower_groups.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroup.BorrowerGroupStatus;

import java.time.LocalDate;

@Getter
@Setter
public class CreateBorrowerGroupRequest {

    private Long branchId;
    private String groupCode;
    private String groupName;
    private String meetingDay;
    private String phone;
    private String address;
    private LocalDate formationDate;
    private BorrowerGroupStatus status;
    private Long createdById;
}
