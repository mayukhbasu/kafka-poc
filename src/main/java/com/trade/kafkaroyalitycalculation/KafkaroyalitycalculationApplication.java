package com.trade.kafkaroyalitycalculation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
public class KafkaroyalitycalculationApplication {

	public static void main(String[] args) {
		SpringApplication.run(KafkaroyalitycalculationApplication.class, args);
	}

}
