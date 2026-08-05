package org.example.iam_charity_backend.expenses.repository;

import org.example.iam_charity_backend.expenses.entity.VendorFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VendorFileRepository extends JpaRepository<VendorFile, Long> {

    List<VendorFile> findByVendorIdOrderByUploadedAtDesc(Long vendorId);
}
