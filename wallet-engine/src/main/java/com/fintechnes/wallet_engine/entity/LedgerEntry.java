package com.fintechnes.wallet_engine.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity 
@Table(name = "ledger_entries")
@Getter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_id",nullable = false,updatable = false)
    private JournalTransaction journal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id",nullable = false,updatable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,updatable = false, length = 10)
    private EntryType entryType;

    @Column(nullable = false,precision = 19, scale = 2, updatable = false)
    private BigDecimal amount;
    
    @Column(nullable = false,precision = 19, scale = 2, updatable = false)
    private BigDecimal balanceAfter;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @PrePersist 
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
    }
}
