package com.fintechnes.wallet_engine.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity 
@Table(name = "journal_transactions")
@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class JournalTransaction {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true,length = 64)
    private String idempotencyKey;

    @Column(nullable = false,unique = true,length = 30)
    private String referenceNumber;

    @Column(nullable = false,length = 30)
    private TransactionType transactionType;

    @Column(length = 255)
    private String description;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @PrePersist 
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
    }
}
