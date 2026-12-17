package com.barbercita;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BarbercitaApplication {

	public static void main(String[] args) {
		SpringApplication.run(BarbercitaApplication.class, args);
	}

}
