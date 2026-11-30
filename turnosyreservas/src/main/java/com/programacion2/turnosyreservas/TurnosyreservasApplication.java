package com.programacion2.turnosyreservas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TurnosyreservasApplication {

	public static void main(String[] args) {
		SpringApplication.run(TurnosyreservasApplication.class, args);
	}

}
