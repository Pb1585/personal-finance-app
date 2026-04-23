package com.finance.app.transaction.repository;

import com.finance.app.transaction.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByUserIdOrderByTransactionDateDesc(Long userId, Pageable pageable);

    Page<Transaction> findByUserIdAndAccountIdOrderByTransactionDateDesc(Long userId, Long accountId, Pageable pageable);

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId " +
           "AND t.type = 'INCOME' AND t.transactionDate BETWEEN :start AND :end")
    BigDecimal getTotalIncomeByPeriod(@Param("userId") Long userId,
                                      @Param("start") LocalDate start,
                                      @Param("end") LocalDate end);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId " +
           "AND t.type = 'EXPENSE' AND t.transactionDate BETWEEN :start AND :end")
    BigDecimal getTotalExpenseByPeriod(@Param("userId") Long userId,
                                       @Param("start") LocalDate start,
                                       @Param("end") LocalDate end);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId " +
           "AND t.category = :category AND t.transactionDate BETWEEN :start AND :end")
    BigDecimal getTotalByCategory(@Param("userId") Long userId,
                                  @Param("category") String category,
                                  @Param("start") LocalDate start,
                                  @Param("end") LocalDate end);
}
