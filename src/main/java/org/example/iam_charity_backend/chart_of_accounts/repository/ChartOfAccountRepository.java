package org.example.iam_charity_backend.chart_of_accounts.repository;

import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChartOfAccountRepository extends JpaRepository<ChartOfAccount, Long> {

    Page<ChartOfAccount> findByCompanyNameOrderByCodeAsc(String companyName, Pageable pageable);

    Optional<ChartOfAccount> findByCompanyNameAndCode(String companyName, String code);

    boolean existsByCompanyNameAndCode(String companyName, String code);

    boolean existsByCompanyNameAndCodeAndIdNot(String companyName, String code, Long id);
}
