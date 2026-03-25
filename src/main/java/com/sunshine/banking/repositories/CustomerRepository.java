package com.sunshine.banking.repositories;

import com.sunshine.banking.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // Crucial for JWT Authentication to find user by email
    Optional<Customer> findByEmail(String email);
    
    // Check if email exists during registration
    boolean existsByEmail(String email);

    Iterable<Customer> findByLastName(String bauer);
}
