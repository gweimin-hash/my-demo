package com.sunshine.banking.repositories;

import com.sunshine.banking.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    // Find account by its unique public number
    Optional<Account> findByAccountNumber(String accountNumber);
    
    // Get all accounts belonging to a specific customer
    List<Account> findByCustomerId(Long customerId);
}