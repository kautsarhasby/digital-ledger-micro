package com.fintechnes.wallet_engine.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fintechnes.wallet_engine.entity.JournalTransaction;

public interface JournalTransactionRepository extends JpaRepository<JournalTransaction,Long> {
    Optional<JournalTransaction> findByIdempotencyKey(String idempotencyKey);
}
