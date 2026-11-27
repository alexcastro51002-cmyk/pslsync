package com.pslsync.talleres;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.pslsync")
@EntityScan(basePackages = "com.pslsync")
@EnableJpaRepositories(basePackages = "com.pslsync")
public class PslsyncApplication {

	public static void main(String[] args) {
		SpringApplication.run(PslsyncApplication.class, args);
	}

}
