package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.CollateralDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollateralDocumentRepository extends JpaRepository<CollateralDocument, Long> {

    List<CollateralDocument> findByCollateralIdOrderByUploadedAtDesc(Long collateralId);

    void deleteByCollateralId(Long collateralId);
}
