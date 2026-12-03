package com.barberia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class Barberia01Application {

	public static void main(String[] args) {
		SpringApplication.run(Barberia01Application.class, args);
	}

}

