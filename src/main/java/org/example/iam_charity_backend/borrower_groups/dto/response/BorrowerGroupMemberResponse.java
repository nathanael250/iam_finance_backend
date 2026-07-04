package org.example.iam_charity_backend.borrower_groups.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember.BorrowerGroupMemberRole;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember.BorrowerGroupMemberStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class BorrowerGroupMemberResponse {

    private Long id;
    private Long borrowerGroupId;
    private String borrowerGroupName;
    private Long borrowerId;
    private String borrowerName;
    private BorrowerGroupMemberRole role;
    private LocalDate joinedAt;
    private BorrowerGroupMemberStatus status;
    private LocalDateTime createdAt;
}
