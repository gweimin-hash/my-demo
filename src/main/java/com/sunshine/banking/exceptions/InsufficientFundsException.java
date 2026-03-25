package com.sunshine.banking.exceptions;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(Long accountId) {
        super(String.format("Insufficient funds in account: %s", accountId) );
    }
}
