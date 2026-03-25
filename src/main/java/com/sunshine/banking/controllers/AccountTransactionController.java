package com.sunshine.banking.controllers;

import com.sunshine.banking.exceptions.AccountNotFoundException;
import com.sunshine.banking.exceptions.CustomerNotFoundException;
import com.sunshine.banking.exceptions.InsufficientFundsException;
import com.sunshine.banking.models.AccountDTO;
import com.sunshine.banking.models.TransactionDTO;
import com.sunshine.banking.services.AccountTransactionService;
import com.sunshine.banking.services.CustomerService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/api/transactions")
public class AccountTransactionController {
    private final AccountTransactionService transactionService;

    public AccountTransactionController(AccountTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/{customerId}")
    public ResponseEntity<String> doTransaction(@PathVariable @NotNull Long customerId, @RequestBody TransactionDTO transaction) throws AccountNotFoundException, InsufficientFundsException, CustomerNotFoundException {
        transactionService.doTransaction(customerId, transaction);
        return ResponseEntity.ok("Transaction completed successfully!");
    }

   @GetMapping("/{customerId}/{accountId}")
   public AccountDTO getAccountStatements(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long accountId) throws AccessDeniedException, CustomerNotFoundException, AccountNotFoundException {
        return transactionService.getAccountStatements(customerId, accountId);
   }
}
