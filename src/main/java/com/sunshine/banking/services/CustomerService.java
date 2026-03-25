package com.sunshine.banking.services;

import com.sunshine.banking.entities.Account;
import com.sunshine.banking.entities.Customer;
import com.sunshine.banking.exceptions.CustomerExistingException;
import com.sunshine.banking.exceptions.CustomerNotFoundException;
import com.sunshine.banking.models.AccountDTO;
import com.sunshine.banking.models.AuditType;
import com.sunshine.banking.models.CustomerDTO;
import com.sunshine.banking.repositories.AccountRepository;
import com.sunshine.banking.repositories.CustomerRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public boolean isEmailRegistered(@NotBlank String email) {
        return customerRepository.existsByEmail(email);
    }

    @Transactional
    public void registerNewCustomer(CustomerDTO customerDTO) throws CustomerExistingException {
        if (isEmailRegistered(customerDTO.getEmail())) {
            throw new CustomerExistingException(String.format("Customer with email ID '%s' already existing", customerDTO.getEmail()));
        }

        Customer customer = new Customer();
        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setEmail(customerDTO.getEmail());
        customer.setPassword(customerDTO.getPassword());
        customer.setRole("ROLE_USER");
        customer = customerRepository.save(customer);

        auditService.createAuditLog(AuditType.CUSTOMER, customer.getId(), "Customer created!", customer.getEmail());
    }

    @Transactional(readOnly = true)
    public CustomerDTO getCustomerDetails(Long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId.toString()));

        List<Account> accountList = accountRepository.findByCustomerId(customerId);
        return CustomerDTO.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .accounts(buildAccountList(accountList))
                .build();
    }

    private List<AccountDTO> buildAccountList(List<Account> accountList) {
        if (CollectionUtils.isEmpty(accountList)) return Collections.emptyList();

        return accountList.stream()
                .map(t -> AccountDTO.builder()
                        .accountId(t.getId())
                        .accountNumber(t.getAccountNumber())
                        .balance(t.getBalance())
                        .rate(t.getRate())
                        .build()
                )
                .toList();
    }

    @Transactional
    public void createAccountForCustomer(@NotNull Long customerId, @NotNull AccountDTO accountDTO) {
        Customer customer = customerRepository.getReferenceById(customerId);
        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountNumber(accountDTO.getAccountNumber());
        account.setRate(accountDTO.getRate());
        account.setBalance(BigDecimal.ZERO);
        account = accountRepository.save(account);
        auditService.createAuditLog(AuditType.ACCOUNT, account.getId(), String.format("Account %d created by user: %s!", account.getId(), customer.getEmail()), customer.getEmail());
    }

    @Transactional(readOnly = true)
    public List<CustomerDTO> loadAllCustomers() {
        List<Customer> customersInDB = customerRepository.findAll();
        return customersInDB.stream().map(
                t -> CustomerDTO.builder()
                        .id(t.getId())
                        .firstName(t.getFirstName())
                        .lastName(t.getLastName())
                        .email(t.getEmail())
                        .build())
                .toList();

    }
}
