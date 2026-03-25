package com.sunshine.banking.validators;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {TransactionValidator.class})
@Documented
public @interface ValidateTransaction {
    String message() default "To account ID must not null for transaction type: TRANSFER";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };

}
