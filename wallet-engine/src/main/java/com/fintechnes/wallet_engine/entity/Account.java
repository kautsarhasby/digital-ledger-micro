package com.fintechnes.wallet_engine.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "accounts")
@Getter
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class Account {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true,length = 20)
    private String accountNumber;

    @Column(nullable = false,length = 20)
    private String ownerName;

    @Column(nullable = false,precision = 19,scale=2)
    private BigDecimal balance;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false, length = 20)  
    private AccountStatus status;

    @Version
    private Long version;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
        if(this.balance == null){
            this.balance = BigDecimal.ZERO;
        }
        if(this.status == null){
            this.status = AccountStatus.ACTIVE;
        }
    }
}
