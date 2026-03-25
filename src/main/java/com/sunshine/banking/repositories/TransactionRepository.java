package com.sunshine.banking.repositories;

import com.sunshine.banking.entities.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<AccountTransaction, Long> {
    
    // Retrieve all transactions for a specific account (Statement)
    // Ordered by most recent first
    List<AccountTransaction> findByAccountIdOrderByCreatedTimeDesc(Long accountId);
    // Retrieve transactions for a specific account (Statement) between date interval
    // Ordered by most recent first for interest calculation
    List<AccountTransaction> findByAccountIdAndCreatedTimeBetweenOrderByCreatedTimeDesc(Long accountId, LocalDateTime from, LocalDateTime to );
}