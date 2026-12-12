package com.fintechnes.wallet_engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableRetry 
@EnableScheduling 
public class WalletEngineApplication {

	public static void main(String[] args) {
		SpringApplication.run(WalletEngineApplication.class, args);
	}

}
