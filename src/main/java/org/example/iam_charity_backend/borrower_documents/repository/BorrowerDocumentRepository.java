package org.example.iam_charity_backend.borrower_documents.repository;

import org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowerDocumentRepository extends JpaRepository<BorrowerDocument, Long> {
}
