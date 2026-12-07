package com.pslsync.talleres;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@SpringBootApplication(scanBasePackages = "com.pslsync")
@AutoConfigurationPackage(basePackages = "com.pslsync")
@EntityScan(basePackages = "com.pslsync")
public class PslsyncApplication {

	public static void main(String[] args) {
		SpringApplication.run(PslsyncApplication.class, args);
	}

}
