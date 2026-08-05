package org.example.iam_charity_backend.account_types.repository;

import org.example.iam_charity_backend.account_types.entity.AccountType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountTypeRepository extends JpaRepository<AccountType, Long> {

    Optional<AccountType> findByName(String name);

    List<AccountType> findByGroupIdOrderByNameAsc(Long groupId);

    List<AccountType> findAllByOrderByNameAsc();
}
