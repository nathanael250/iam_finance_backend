package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.CollectionNote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollectionNoteRepository extends JpaRepository<CollectionNote, Long> {

    Page<CollectionNote> findByLoanIdOrderByCreatedAtDesc(Long loanId, Pageable pageable);
}
