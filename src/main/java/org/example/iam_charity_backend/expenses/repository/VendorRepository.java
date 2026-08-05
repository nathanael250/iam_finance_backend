package org.example.iam_charity_backend.expenses.repository;

import org.example.iam_charity_backend.expenses.entity.Vendor;
import org.example.iam_charity_backend.expenses.entity.Vendor.VendorStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VendorRepository extends JpaRepository<Vendor, Long> {

    boolean existsByVendorNumber(String vendorNumber);

    @Query("""
            SELECT v FROM Vendor v
            WHERE (:status IS NULL OR v.status = :status)
            AND (:companyName IS NULL OR LOWER(v.companyName) LIKE LOWER(CONCAT('%', :companyName, '%')))
            AND (:phoneNumber IS NULL OR v.phoneNumber LIKE CONCAT('%', :phoneNumber, '%'))
            ORDER BY v.createdAt DESC
            """)
    List<Vendor> findFiltered(
            @Param("status") VendorStatus status,
            @Param("companyName") String companyName,
            @Param("phoneNumber") String phoneNumber
    );
}
