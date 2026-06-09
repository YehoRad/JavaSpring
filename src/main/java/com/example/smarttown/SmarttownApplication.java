package com.example.smarttown;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling; // імпорт

@SpringBootApplication
@EnableScheduling
public class SmarttownApplication {
	public static void main(String[] args) {
		SpringApplication.run(SmarttownApplication.class, args);
	}
}