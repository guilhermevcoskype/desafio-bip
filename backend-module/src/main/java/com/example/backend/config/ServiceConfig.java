package com.example.backend.config;

import com.example.backend.repository.BeneficioRepository;
import com.example.backend.service.BeneficioService;
import com.example.backend.service.BeneficioServiceImpl;
import com.example.ejb.BeneficioEjbService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfig {

    @Bean
    public BeneficioEjbService beneficioEjbService() {
        return new BeneficioEjbService();
    }

    @Bean
    public BeneficioService beneficioService(BeneficioEjbService ejbService, BeneficioRepository repository) {
        return new BeneficioServiceImpl(ejbService, repository);
    }
}