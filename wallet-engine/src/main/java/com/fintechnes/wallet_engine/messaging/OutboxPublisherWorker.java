package com.fintechnes.wallet_engine.messaging;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fintechnes.wallet_engine.entity.OutboxEvent;
import com.fintechnes.wallet_engine.entity.OutboxStatus;
import com.fintechnes.wallet_engine.repository.OutboxEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component 
@RequiredArgsConstructor 
@Slf4j 
public class OutboxPublisherWorker {
    
    public final static String TRANSFER_TOPIC = "wallet.transfer.events";

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String,String> kafkaTemplate;

    @Scheduled(fixedDelay = 2000)
    public void publishPendingEvents() {
        List<OutboxEvent> pendingEvents = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

        for (OutboxEvent event : pendingEvents) {
            try{
                kafkaTemplate.send(TRANSFER_TOPIC,event.getAggregateId(),event.getPayload()).get();

                event.setStatus(OutboxStatus.SENT);
                event.setProcessedAt(LocalDateTime.now());
                outboxRepository.save(event);

                log.info("[OUTBOX EVENT] successfully published {} event to {} topic",
                    event.getAggregateId(),TRANSFER_TOPIC
                );
            } catch (Exception e) {
                log.error("[OUTBOX ERROR] Failed to send {} event to kafka",
                    event.getAggregateId(), e.getMessage()
                );
            }
        }
     
    }
}
