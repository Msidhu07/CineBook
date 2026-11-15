package com.cinebook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication //combines three main capabilities 1) @Configaration 2) @EnableAutoConfigaration 3) @ComponentScan
public class CineBookApplication {

	public static void main(String[] args) {
		SpringApplication.run(CineBookApplication.class, args);
	}

}
