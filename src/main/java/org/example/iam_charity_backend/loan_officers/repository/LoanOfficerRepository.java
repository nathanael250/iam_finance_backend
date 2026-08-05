package org.example.iam_charity_backend.loan_officers.repository;

import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanOfficerRepository extends JpaRepository<LoanOfficer, Long> {
}
