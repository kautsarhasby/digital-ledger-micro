package com.fintechnes.wallet_engine.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fintechnes.wallet_engine.TransferService;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor 
public class TransferController{

    private final TransferService transferService;
    
    @PostMapping
    public ResponseEntity<?> transfer(@RequestBody Map<String,Object> req) {
        String idempotencyKey = req.get("idempotencyKey").toString();
        String fromAccount = req.get("fromAccount").toString();
        String toAccount = req.get("toAccount").toString();
        BigDecimal amount = new BigDecimal(req.get("amount").toString());
        String description = req.get("description") != null ? req.get("description").toString() : null;

        return ResponseEntity.ok(
                transferService.transfer(idempotencyKey, fromAccount, toAccount, amount, description)
        );
        
        
    }
    

}