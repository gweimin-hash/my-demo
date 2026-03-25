package com.sunshine.banking.services;

import com.sunshine.banking.entities.Account;
import com.sunshine.banking.entities.AccountTransaction;
import com.sunshine.banking.entities.Customer;
import com.sunshine.banking.exceptions.AccountAccessDeniedException;
import com.sunshine.banking.exceptions.AccountNotFoundException;
import com.sunshine.banking.exceptions.CustomerNotFoundException;
import com.sunshine.banking.exceptions.InsufficientFundsException;
import com.sunshine.banking.models.*;
import com.sunshine.banking.repositories.AccountRepository;
import com.sunshine.banking.repositories.CustomerRepository;
import com.sunshine.banking.repositories.TransactionRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountTransactionService {
    private static final Logger log = LoggerFactory.getLogger(AccountTransactionService.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final AuditService auditService;

    @Transactional(rollbackFor = {InsufficientFundsException.class, AccountAccessDeniedException.class, CustomerNotFoundException.class, AccountNotFoundException.class})
    public void doTransaction(@NotNull Long customerId, TransactionDTO transaction) throws AccountAccessDeniedException, InsufficientFundsException, AccountNotFoundException, CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new CustomerNotFoundException(customerId.toString()));
        Account source = accountRepository.findById(transaction.getSourceAccountId())
                .orElseThrow(() -> new AccountNotFoundException(String.format("Account with ID '%d' not found", transaction.getSourceAccountId())));
        if(!source.getCustomer().getId().equals(customerId)){
            throw new AccountAccessDeniedException(String.format("Account with ID '%d' access denied  user %s", transaction.getSourceAccountId(), customer.getEmail()));
        }
        Account target = null;
        if(TransactionType.TRANSFER == transaction.getTransactionType()){
            target = accountRepository.findById(transaction.getTargetAccountId())
                    .orElseThrow(() -> new AccountNotFoundException(String.format("Account with ID '%d' not found", transaction.getTargetAccountId())));
            if (!target.getCustomer().getId().equals(customerId)) {
                throw new AccountAccessDeniedException(String.format("Account with ID '%d' access denied  user %s", transaction.getTargetAccountId(), customer.getEmail()));
            }
        }

        switch (transaction.getTransactionType()) {
            case DEPOSIT -> deposit(source, transaction.getAmount());
            case WITHDRAWAL -> withdrawal(source, transaction.getAmount());
            case TRANSFER ->
                    processTransfer(source,  target, transaction.getAmount());
        }

    }

    private void processTransfer(Account source, Account destination, BigDecimal amount) throws InsufficientFundsException, AccountNotFoundException {

        // 1. Validation: Check for sufficient funds
        if (source.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(source.getId());
        }

        // 2. Update Balances
        source.setBalance(source.getBalance().subtract(amount));
        destination.setBalance(destination.getBalance().add(amount));

        // 3. Save updated accounts
        accountRepository.save(source);
        accountRepository.save(destination);

        // 4. Create Ledger Entries (Transactions)
        createTransactionRecord(source, amount.negate(), TransactionType.TRANSFER, "Transfer to " + destination.getId());
        createTransactionRecord(destination, amount, TransactionType.TRANSFER, "Transfer from " + source.getId());

        // 5. Audit account change
        auditService.createAuditLog(AuditType.ACCOUNT, source.getId(), "Transfer from " + source.getId(), source.getCustomer().getEmail());
        auditService.createAuditLog(AuditType.ACCOUNT, destination.getId(), "Transfer to  " + destination.getId(), destination.getCustomer().getEmail());
        log.info(String.format("Transfer from account %d to account %d done successfully", source.getId(), destination.getId()));
    }

    private void deposit(Account account, BigDecimal amount) throws AccountNotFoundException {

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        createTransactionRecord(account, amount, TransactionType.DEPOSIT, "Cash Deposit");
        auditService.createAuditLog(AuditType.ACCOUNT, account.getId(), "Cash deposited to  " + account.getId(), account.getCustomer().getEmail());
        log.info(String.format("Cash deposit to account %d done successfully", account.getId()));
    }

    private void withdrawal(Account account, BigDecimal amount) {

        // 1. Validation: Check for sufficient funds
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(account.getId());
        }

        // 2. Update Balances
        account.setBalance(account.getBalance().subtract(amount));

        // 3. Save updated accounts
        accountRepository.save(account);
        createTransactionRecord(account, amount, TransactionType.DEPOSIT, "Cash Withdrawal");
        auditService.createAuditLog(AuditType.ACCOUNT, account.getId(), "Cash withdrawal from " + account.getId(), account.getCustomer().getEmail());
        log.info(String.format("Cash withdrawal from account %d done successfully", account.getId()));
    }

    private void createTransactionRecord(Account account, BigDecimal amount, TransactionType type, String desc) {
        AccountTransaction transaction = new AccountTransaction();
        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setDescription(desc);
        transactionRepository.save(transaction);
    }

    @Transactional(readOnly = true)
    public List<AccountTransaction> getStatements(Long accountId) {
        return transactionRepository.findByAccountIdOrderByCreatedTimeDesc(accountId);
    }

    @Transactional(readOnly = true)
    public AccountDTO getAccountStatements(@NotNull Long customerId, @NotNull Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(String.format("Account with ID '%d' not found", accountId)));
        if(!account.getCustomer().getId().equals(customerId)){
            throw new AccountAccessDeniedException(String.format("Account with ID %d access denied  customer ID %d", accountId, customerId));
        }
        List<AccountTransaction> transactions = transactionRepository.findByAccountIdOrderByCreatedTimeDesc(accountId);
        List<StatementDTO> statements = transactions.stream()
                .map(t -> new StatementDTO(t.getType(), t.getAmount(), t.getDescription(), t.getCreatedTime()))
                .toList();
        return AccountDTO.builder().accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .statements(statements)
                .build();
    }
}