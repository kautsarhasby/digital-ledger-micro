package com.fintechnes.wallet_engine.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.fintechnes.wallet_engine.entity.Account;
import com.fintechnes.wallet_engine.entity.AccountStatus;
import com.fintechnes.wallet_engine.entity.EntryType;
import com.fintechnes.wallet_engine.entity.JournalTransaction;
import com.fintechnes.wallet_engine.entity.LedgerEntry;
import com.fintechnes.wallet_engine.entity.PaymentStatus;
import com.fintechnes.wallet_engine.entity.TransactionType;
import com.fintechnes.wallet_engine.repository.AccountRepository;
import com.fintechnes.wallet_engine.repository.JournalTransactionRepository;
import com.fintechnes.wallet_engine.repository.LedgerEntryRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class AccountService {
    
    private final AccountRepository accountRepository;
    private final JournalTransactionRepository journalRepository;
    private final LedgerEntryRepository ledgerRepository;

    @Transactional 
    public Account createAccount(String ownerName){
        String accNumber = "WLT-" + (100000 +(int) (Math.random() * 900000));
        Account account = Account.builder()
                        .accountNumber(accNumber)
                        .balance(BigDecimal.ZERO)
                        .ownerName(ownerName)
                        .status(AccountStatus.ACTIVE)
                        .build();
        return accountRepository.save(account);
    }

    @Transactional 
    public Map<String,Object> topUp(String idempotencyKey, String accountNumber,BigDecimal amount){
        if(amount.compareTo(BigDecimal.ZERO) <= 0 ){
            throw new IllegalArgumentException("Top up amount must bigger than zero");
        }

        if(journalRepository.findByIdempotencyKey(idempotencyKey).isPresent()){
            return Map.of("idempotencyKey",idempotencyKey,
                            "status", PaymentStatus.ALREADY_PROCESSED
            );
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                            .orElseThrow(()-> new RuntimeException("Account not found : "+ accountNumber));
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);

        JournalTransaction journal =  journalRepository.save(JournalTransaction.builder()
                                        .idempotencyKey(idempotencyKey)
                                        .referenceNumber("JRN-" + UUID.randomUUID().toString().substring(0,8).toUpperCase())
                                        .transactionType(TransactionType.TOPUP)
                                        .description("Top up balance to " + accountNumber)
                                        .build());

        ledgerRepository.save(LedgerEntry.builder()
                            .journal(journal)
                            .account(account)
                            .entryType(EntryType.CREDIT)
                            .amount(amount)
                            .balanceAfter(newBalance)
                        .build());

        return Map.of(
            "referenceNumber", journal.getReferenceNumber(),
            "accountNumber", accountNumber,
            "amount", amount,
            "currentBalance",newBalance,
            "status", PaymentStatus.SUCCESSS
        );                                                                                  
    }

    public Map<String,Object> getAccountStatement(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                        .orElseThrow(()-> new RuntimeException("Account not found" + accountNumber));

        List<Map<String,Object>> mutation = ledgerRepository
                                    .findByAccountAccountNumberOrderByCreatedAtDesc(accountNumber)
                                    .stream()
                                    .map(entry-> Map.<String,Object>of(
                                        "type", entry.getEntryType(),
                                        "anount", entry.getAmount(),
                                        "balanceAfter", entry.getBalanceAfter(),
                                        "createdAt", entry.getCreatedAt()
                                    ))
                                    .toList();

        return Map.of(
            "accountNumber", account.getAccountNumber(),
            "ownerName", account.getOwnerName(),
            "balance", account.getBalance(),
            "version", account.getVersion(),
            "mutation", mutation
        );
    }


}
