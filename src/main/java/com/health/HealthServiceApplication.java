package com.health;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@ComponentScan(basePackages = {"com.health"})
public class HealthServiceApplication extends SpringBootServletInitializer {

	public static void main(String[] args) {
		SpringApplication.run(HealthServiceApplication.class, args);
		
		System.out.println(" 75Health New EHR ");
	}

}
