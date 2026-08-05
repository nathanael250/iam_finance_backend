package org.example.iam_charity_backend.bank_accounts.repository;

import org.example.iam_charity_backend.bank_accounts.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    boolean existsByAccountNumberIgnoreCase(String accountNumber);
    boolean existsByAccountNumberIgnoreCaseAndIdNot(String accountNumber, Long id);
    List<BankAccount> findByActiveOrderByBankNameAscAccountNameAsc(Boolean active);
    List<BankAccount> findAllByOrderByBankNameAscAccountNameAsc();
    List<BankAccount> findByDefaultAccountTrue();
    Optional<BankAccount> findFirstByDefaultAccountTrueAndActiveTrue();
}
