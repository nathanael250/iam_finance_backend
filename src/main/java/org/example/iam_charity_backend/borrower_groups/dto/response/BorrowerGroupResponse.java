package org.example.iam_charity_backend.borrower_groups.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroup.BorrowerGroupStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class BorrowerGroupResponse {

    private Long id;
    private Long branchId;
    private String branchName;
    private String groupCode;
    private String groupName;
    private String meetingDay;
    private String phone;
    private String address;
    private LocalDate formationDate;
    private BorrowerGroupStatus status;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
}
