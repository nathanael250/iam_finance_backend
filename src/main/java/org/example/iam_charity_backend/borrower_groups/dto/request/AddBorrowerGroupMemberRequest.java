package org.example.iam_charity_backend.borrower_groups.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember.BorrowerGroupMemberRole;
import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember.BorrowerGroupMemberStatus;

import java.time.LocalDate;

@Getter
@Setter
public class AddBorrowerGroupMemberRequest {

    private Long borrowerId;
    private BorrowerGroupMemberRole role;
    private LocalDate joinedAt;
    private BorrowerGroupMemberStatus status;
}
