package com.carddav4j.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class Carddav4jServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(Carddav4jServerApplication.class, args);
	}

}
