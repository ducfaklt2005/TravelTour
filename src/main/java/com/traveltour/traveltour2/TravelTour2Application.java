package com.traveltour.traveltour2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TravelTour2Application {

	public static void main(String[] args) {
		SpringApplication.run(TravelTour2Application.class, args);
	}

}
