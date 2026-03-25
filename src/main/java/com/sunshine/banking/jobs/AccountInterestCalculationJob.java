package com.sunshine.banking.jobs;

import com.sunshine.banking.entities.Account;
import com.sunshine.banking.entities.AccountTransaction;
import com.sunshine.banking.repositories.AccountRepository;
import com.sunshine.banking.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountInterestCalculationJob {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Async
    @Scheduled(cron = "${cron.job.interest}")
    public void runScheduledJob(){
        log.info("Job for calculating account interest stated...");
        calculateAccountsInterest();
        log.info("Job for calculating account interest stated...");
    }

    private void calculateAccountsInterest() {
        LocalDateTime now = LocalDateTime.now();
        List<Account> accountList = accountRepository.findAll();
        try (var interestExecutor = Executors.newFixedThreadPool(5)) {
            for(Account account : accountList){
                Runnable singleAccountCalculation = ()-> calculateSingleAccountInterest(account, now);
                interestExecutor.execute(singleAccountCalculation);
            }
            interestExecutor.shutdown();
        }
    }

    private void calculateSingleAccountInterest(Account account, LocalDateTime periodEnd) {
        LocalDateTime periodStart = account.getLastCalculationDate() == null ? account.getCreatedAt() : account.getLastCalculationDate();
        List<AccountTransaction>  transactions = transactionRepository.findByAccountIdAndCreatedTimeBetweenOrderByCreatedTimeDesc(account.getId(), periodStart, periodEnd);
        BigDecimal interest = BigDecimal.ZERO;
        LocalDateTime lastCaculationEndDate = periodEnd;
        BigDecimal balance = account.getBalance();
        long daysBetween = 0;
        BigDecimal interestPerday = new BigDecimal(account.getRate()).divide(new BigDecimal(365), RoundingMode.DOWN);
        for(var transaction : transactions ){
            daysBetween = Duration.between(transaction.getCreatedTime(), lastCaculationEndDate).toDays();

            interest = interest.add(balance.multiply(interestPerday));
            // should be calculated with transaction type: DEPOSIT, WITHDRAL, TRANSFER
            balance = balance.add(transaction.getAmount()); // TODO: or substract(transactionAmount), depends on type
            lastCaculationEndDate = transaction.getCreatedTime();
        }
        // calculate last period between after last calculation time;
        daysBetween = Duration.between(periodStart, lastCaculationEndDate).toDays();
        interest = interest.add(balance.multiply(interestPerday)); // TODO: or substract(transactionAmount), depends on type
        // TODO: Save account new balance and update last interest calculation date as periodEnd
    }
}
