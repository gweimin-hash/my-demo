package com.sunshine.banking.services;

import com.sunshine.banking.entities.Customer;
import com.sunshine.banking.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        Optional<Customer> customerOptional = customerRepository.findByEmail(userName);
        if (customerOptional.isEmpty()) {
            throw new UsernameNotFoundException(String.format("Username %s not found", userName));
        }

        Customer customer = customerOptional.get();

        return org.springframework.security.core.userdetails.User.builder()
                .username(customer.getEmail())
                .password(customer.getPassword())
                .authorities(new ArrayList<>())
                .build();
    }
}
