package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EntityScan(basePackages = {"com.example.ejb.model"})
@EnableTransactionManagement
public class BackendModuleApplication {

	public static void main(String[] args) {

        SpringApplication.run(BackendModuleApplication.class, args);
	}

}
