package com.example.TingooG;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling 
public class TingooGApplication {

	public static void main(String[] args) {
		SpringApplication.run(TingooGApplication.class, args);
	}

}
