package com.fintechnes.wallet_engine.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fintechnes.wallet_engine.entity.Account;
import com.fintechnes.wallet_engine.service.AccountService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/accounts")
@RequiredArgsConstructor 
public class AccountController {
    
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<Account> create(@RequestBody Map<String,Object> req){
        return ResponseEntity.ok(accountService.createAccount(req.get("ownerName").toString()));
    }

    @PostMapping("/topup")
    public ResponseEntity<?> topUp(@RequestBody Map<String,Object> req) {
        String idempotencyKey = req.get("idempotencyKey").toString();
        String accountNumber = req.get("accountNumber").toString();
        BigDecimal amount = new BigDecimal (req.get("amount").toString());
        
        return ResponseEntity.ok(accountService.topUp(idempotencyKey, accountNumber, amount));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<?> getStatement(@PathVariable String accountNumber){
        return ResponseEntity.ok(accountService.getAccountStatement(accountNumber));
    }
    
}
