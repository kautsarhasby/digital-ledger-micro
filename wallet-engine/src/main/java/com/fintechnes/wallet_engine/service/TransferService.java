package com.fintechnes.wallet_engine.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import com.fintechnes.wallet_engine.entity.Account;
import com.fintechnes.wallet_engine.entity.AccountStatus;
import com.fintechnes.wallet_engine.entity.EntryType;
import com.fintechnes.wallet_engine.entity.JournalTransaction;
import com.fintechnes.wallet_engine.entity.LedgerEntry;
import com.fintechnes.wallet_engine.entity.OutboxEvent;
import com.fintechnes.wallet_engine.entity.OutboxStatus;
import com.fintechnes.wallet_engine.entity.PaymentStatus;
import com.fintechnes.wallet_engine.entity.TransactionType;
import com.fintechnes.wallet_engine.repository.AccountRepository;
import com.fintechnes.wallet_engine.repository.JournalTransactionRepository;
import com.fintechnes.wallet_engine.repository.LedgerEntryRepository;
import com.fintechnes.wallet_engine.repository.OutboxEventRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Service 
@Slf4j 
@RequiredArgsConstructor 
public class TransferService {
    
    private final AccountRepository accountRepository;
    private final JournalTransactionRepository journalRepository;
    private final LedgerEntryRepository ledgerRepository;
    private final StringRedisTemplate redisTemplate;
    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;


    public Map<String, Object> transfer(
        String idempotencyKey,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        String description
    ){
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Transfer amount must greater than 0");
        }
        if(fromAccountNumber.equals(toAccountNumber)){
            throw new IllegalArgumentException("Transfer amount must greater than 0");         
        }

        String redisKey = "wallet:transfer:idem:" + idempotencyKey;
        Boolean isNew = redisTemplate.opsForValue()
                        .setIfAbsent(redisKey,"LOCKED", Duration.ofHours(24));

        if (Boolean.FALSE.equals(isNew)){
            log.warn("DUPLICATE TRANSFER DETECTED! idempotencyKey: {}", idempotencyKey);
            return Map.of(
                "idempotencyKey", idempotencyKey,
                "status", PaymentStatus.ALREADY_PROCESSED,
                "message", "This transaction have been processed"
            );
        }
        
        try {
            return executeTransferWithRetry(idempotencyKey, fromAccountNumber, toAccountNumber, amount, description);
        } catch (Exception e) {
            redisTemplate.delete(redisKey);
            throw e;
        }
    }


    @Retryable(
        retryFor = OptimisticLockingFailureException.class,
        maxAttempts = 3,
        backoff = @Backoff(delay = 100)
    )
    @Transactional 
    public Map<String,Object> executeTransferWithRetry(
        String idempotencyKey,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        String description   
    ){
        if(journalRepository.findByIdempotencyKey(idempotencyKey).isPresent()){
            return Map.of("idempotencyKey",idempotencyKey,"status",PaymentStatus.ALREADY_PROCESSED);
        }

        Account sender = accountRepository.findByAccountNumber(fromAccountNumber)
                        .orElseThrow(()-> new RuntimeException("Sender not found " + fromAccountNumber));

        Account receiver = accountRepository.findByAccountNumber(toAccountNumber)
                            .orElseThrow(()-> new RuntimeException("Receiver not found " + fromAccountNumber));

        if (sender.getStatus() != AccountStatus.ACTIVE || receiver.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("One of the account is not active");
        }

        if (sender.getBalance().compareTo(amount) < 0){
             throw new IllegalStateException("Inufficient balance, Current balance : " + sender.getBalance());
        }
        
        BigDecimal senderNewBalance = sender.getBalance().subtract(amount);
        BigDecimal receiverNewBalance = sender.getBalance().add(amount);

        sender.setBalance(senderNewBalance);
        receiver.setBalance(receiverNewBalance);

        accountRepository.save(sender);
        accountRepository.save(receiver);

        String refNumber = "TRF-" + UUID.randomUUID().toString().substring(0,8).toUpperCase();
        JournalTransaction journal = journalRepository.save(JournalTransaction.builder()
                                .idempotencyKey(idempotencyKey)
                                .referenceNumber(refNumber)
                                .transactionType(TransactionType.TRANSFER)
                                .description(description != null ? description : "Transferred to " + toAccountNumber)
                                .build());

        // Sender
        ledgerRepository.save(LedgerEntry.builder()
                        .journal(journal)
                        .account(sender)
                        .entryType(EntryType.DEBIT)
                        .amount(amount)
                        .balanceAfter(senderNewBalance)
                        .build());

        // Receiver
        ledgerRepository.save(LedgerEntry.builder()
                        .journal(journal)
                        .account(receiver)
                        .entryType(EntryType.CREDIT)
                        .amount(amount)
                        .balanceAfter(receiverNewBalance)
                        .build());
        Map<String,Object> responsePayload = Map.of(
                    "referenceNumber", refNumber,
                "idempotencyKey", idempotencyKey,
                "fromAccount", fromAccountNumber,
                "toAccount", toAccountNumber,
                "amount", amount,
                "senderRemainingBalance", senderNewBalance,
                "status", PaymentStatus.SUCCESSS
        );
        
        try {
            String jsonPayload = objectMapper.writeValueAsString(responsePayload);
            outboxRepository.save(OutboxEvent.builder()
                            .aggregateType("TRANSFER")
                            .aggregateId(refNumber)
                            .payload(jsonPayload)
                            .status(OutboxStatus.PENDING)
                            .build());
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialization outbox payload", e);
        }

        return responsePayload;
    }
}
