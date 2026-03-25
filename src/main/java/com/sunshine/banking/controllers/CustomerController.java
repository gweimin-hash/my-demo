package com.sunshine.banking.controllers;

import com.sunshine.banking.exceptions.CustomerExistingException;
import com.sunshine.banking.exceptions.CustomerNotFoundException;
import com.sunshine.banking.models.AccountDTO;
import com.sunshine.banking.models.CustomerDTO;
import com.sunshine.banking.models.LoginDTO;
import com.sunshine.banking.services.CustomUserDetailsService;
import com.sunshine.banking.services.CustomerService;
import com.sunshine.banking.utils.JWTTokenUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@Slf4j
public class CustomerController {
    private final AuthenticationManager authenticationManager;
    private final CustomerService customerService;
    private final CustomUserDetailsService userDetailsService;
    private final JWTTokenUtils jwtTokenUtils;
    private final PasswordEncoder passwordEncoder;

    public CustomerController(AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService, CustomerService customerService, JWTTokenUtils jwtTokenUtils, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.customerService = customerService;
        this.jwtTokenUtils = jwtTokenUtils;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody CustomerDTO customerRequest) throws CustomerExistingException {
        try {
            customerRequest.setPassword(passwordEncoder.encode(customerRequest.getPassword()));
            customerService.registerNewCustomer(customerRequest);
        } catch (Exception e) {
            log.error("Something wrong with Repository");
        }
        return ResponseEntity.ok("Customer registered successfully");
    }

    @GetMapping
    public List<CustomerDTO> getCustomerWithAccounts() throws CustomerNotFoundException {
        return customerService.loadAllCustomers();
    }

    @GetMapping("/{customerId}")
    public CustomerDTO getCustomerWithAccounts(@PathVariable @NotNull Long customerId) throws CustomerNotFoundException {
        return customerService.getCustomerDetails(customerId);
    }

    @PostMapping("/{customerId}")
    public ResponseEntity<String> createAccountForCustomer(@PathVariable @NotNull long customerId, @RequestBody @NotNull AccountDTO accountDTO) throws CustomerNotFoundException {
        customerService.createAccountForCustomer(customerId, accountDTO);
        return ResponseEntity.ok("Account created for customer!");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody @Valid @NotNull LoginDTO login) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(login.getEmail(), login.getPassword())
        );

        UserDetails user = userDetailsService.loadUserByUsername(login.getEmail());
        String token = jwtTokenUtils.generateUserToken(user);
        return ResponseEntity.ok(token);
    }
}
