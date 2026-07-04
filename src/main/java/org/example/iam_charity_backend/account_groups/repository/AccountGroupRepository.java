package org.example.iam_charity_backend.account_groups.repository;

import org.example.iam_charity_backend.account_groups.entity.AccountGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountGroupRepository extends JpaRepository<AccountGroup, Long> {

    Optional<AccountGroup> findByName(String name);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);
}
