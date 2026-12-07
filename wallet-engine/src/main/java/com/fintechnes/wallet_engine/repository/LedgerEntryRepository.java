package com.fintechnes.wallet_engine.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fintechnes.wallet_engine.entity.LedgerEntry;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry,Long>{
    List<LedgerEntry> findByAccountAccountNumberOrderByCreatedAtDesc(String accountNumber);
}
