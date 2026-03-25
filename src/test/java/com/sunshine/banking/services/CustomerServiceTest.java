package com.sunshine.banking.services;

import com.sunshine.banking.entities.AuditLog;
import com.sunshine.banking.entities.Customer;
import com.sunshine.banking.exceptions.CustomerExistingException;
import com.sunshine.banking.models.CustomerDTO;
import com.sunshine.banking.repositories.AccountRepository;
import com.sunshine.banking.repositories.AuditRepository;
import com.sunshine.banking.repositories.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith({MockitoExtension.class})
public class CustomerServiceTest {
    @Mock
    CustomerRepository customerRepository;

    @Mock
    AccountRepository accountRepository;

    @Mock
    AuditRepository auditRepository;


    @Test
    void customer_should_be_saved_and_audit_logged(){
        String email = "firstemail@banking.com";
        AuditService auditService = new AuditService(auditRepository);
        CustomerService customerService = new CustomerService(customerRepository, accountRepository, auditService);
        CustomerDTO customerDTO = CustomerDTO.builder()
                .firstName("firstName")
                .lastName("lastName")
                .email(email)
                .password("secret_password")
                .build();
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setEmail(customerDTO.getEmail());

        when(customerRepository.existsByEmail(eq(email))).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);
        customerService.registerNewCustomer(customerDTO);
        verify(customerRepository).save(any(Customer.class));
        verify(auditRepository).save(any(AuditLog.class));
    }

    @Test
    void customer_should_not_be_saved_with_exception(){
        String email = "firstemail2@banking.com";
        AuditService auditService = new AuditService(auditRepository);
        CustomerService customerService = new CustomerService(customerRepository, accountRepository, auditService);
        CustomerDTO customerDTO = CustomerDTO.builder()
                .firstName("firstName")
                .lastName("lastName")
                .email(email)
                .password("secret_password")
                .build();

        when(customerRepository.existsByEmail(eq(email))).thenReturn(true);
        assertThatExceptionOfType(CustomerExistingException.class).isThrownBy(()->customerService.registerNewCustomer(customerDTO));
        verify(customerRepository,never()).save(any(Customer.class));
        verify(auditRepository, never()).save(any(AuditLog.class));
    }
}
