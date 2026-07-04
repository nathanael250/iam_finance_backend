package org.example.iam_charity_backend.borrowers.repository;

import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BorrowerRepository extends JpaRepository<Borrower, Long> {

    Optional<Borrower> findByClientNumber(String clientNumber);

    boolean existsByClientNumber(String clientNumber);

    boolean existsByClientNumberAndIdNot(String clientNumber, Long id);
}
