package com.sunshine.banking.exceptions;

public class CustomerNotFoundException extends Exception {
    public CustomerNotFoundException(String username) {
        super(String.format("Customer with email '%s' not found", username));
    } 
}
