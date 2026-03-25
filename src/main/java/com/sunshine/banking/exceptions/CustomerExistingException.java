package com.sunshine.banking.exceptions;

public class CustomerExistingException extends RuntimeException {
    public CustomerExistingException(String message) {
        super(message);
    }
}
