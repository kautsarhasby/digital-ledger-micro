package com.fintechnes.wallet_engine.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fintechnes.wallet_engine.entity.OutboxEvent;
import com.fintechnes.wallet_engine.entity.OutboxStatus;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent,Long> {
    List<OutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
