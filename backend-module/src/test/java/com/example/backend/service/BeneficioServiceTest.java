package com.example.backend.service;

import com.example.ejb.BeneficioEjbService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BeneficioServiceTest {

    @Mock
    private BeneficioEjbService ejbService;

    @InjectMocks
    private BeneficioServiceImpl service;

    @Test
    void deveChamarEjbAoTransferir() {
        BigDecimal valor = new BigDecimal("100.00");
        service.transfer(1L, 2L, valor);

        // Verifica se o método do EJB foi chamado exatamente uma vez
        verify(ejbService, times(1)).transfer(1L, 2L, valor);
    }
}