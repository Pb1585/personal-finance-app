package com.finance.app.account.repository;

import com.finance.app.account.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByUserIdAndActiveTrue(Long userId);
    Optional<Account> findByIdAndUserId(Long id, Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);

    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.user.id = :userId AND a.active = true")
    BigDecimal getTotalBalanceByUserId(Long userId);
}
