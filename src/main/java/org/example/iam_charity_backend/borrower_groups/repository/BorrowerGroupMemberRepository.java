package org.example.iam_charity_backend.borrower_groups.repository;

import org.example.iam_charity_backend.borrower_groups.entity.BorrowerGroupMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowerGroupMemberRepository extends JpaRepository<BorrowerGroupMember, Long> {

    boolean existsByBorrowerGroupIdAndBorrowerId(Long borrowerGroupId, Long borrowerId);
}
