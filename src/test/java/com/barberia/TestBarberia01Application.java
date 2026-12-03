package com.barberia;

import org.springframework.boot.SpringApplication;

public class TestBarberia01Application {

	public static void main(String[] args) {
		SpringApplication.from(Barberia01Application::main).with(TestcontainersConfiguration.class).run(args);
	}

}
