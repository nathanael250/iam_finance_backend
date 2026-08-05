package org.example.iam_charity_backend.loans.repository;

import org.example.iam_charity_backend.loans.entity.CollateralImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollateralImageRepository extends JpaRepository<CollateralImage, Long> {

    List<CollateralImage> findByCollateralIdOrderByUploadedAtDesc(Long collateralId);

    long countByCollateralId(Long collateralId);

    void deleteByCollateralId(Long collateralId);
}
