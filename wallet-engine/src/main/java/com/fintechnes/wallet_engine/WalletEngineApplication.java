package com.fintechnes.wallet_engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry 
public class WalletEngineApplication {

	public static void main(String[] args) {
		SpringApplication.run(WalletEngineApplication.class, args);
	}

}
