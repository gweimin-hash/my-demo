package com.sunshine.banking.validators;

import com.sunshine.banking.models.TransactionDTO;
import com.sunshine.banking.models.TransactionType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TransactionValidator implements ConstraintValidator<ValidateTransaction, TransactionDTO> {
    @Override
    public boolean isValid(TransactionDTO transactionRequest, ConstraintValidatorContext constraintValidatorContext) {
        return (TransactionType.TRANSFER == transactionRequest.getTransactionType() && transactionRequest.getTargetAccountId() != null)
                || (TransactionType.TRANSFER != transactionRequest.getTransactionType() && transactionRequest.getTargetAccountId() == null);
    }
}
