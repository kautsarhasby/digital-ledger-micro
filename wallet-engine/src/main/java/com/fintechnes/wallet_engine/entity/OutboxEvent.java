package com.fintechnes.wallet_engine.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity 
@Table(name = "outbox_events")
@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class OutboxEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,length = 50)
    private String aggregateType;

    @Column(nullable = false,length = 50)
    private String aggregateId;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 50)
    private OutboxStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime processedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = OutboxStatus.PENDING;
        }
    }
}
