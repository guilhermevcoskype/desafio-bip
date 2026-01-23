package com.example.ejb;

import com.example.ejb.model.Beneficio;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioEjbServiceTest {

    @Mock
    private EntityManager em;

    @InjectMocks
    private BeneficioEjbService ejbService;

    @Test
    void deveLancarExcecaoQuandoSaldoForInsuficiente() {

        Beneficio origem = new Beneficio();
        origem.setId(1L);
        origem.setNome("Conta Origem");
        origem.setValor(new BigDecimal("50.00"));

        Beneficio destino = new Beneficio();
        destino.setId(2L);
        destino.setValor(new BigDecimal("100.00"));

        when(em.find(Beneficio.class, 1L)).thenReturn(origem);
        when(em.find(Beneficio.class, 2L)).thenReturn(destino);

        // Assegurar de que a exceção é lançada
        assertThrows(RuntimeException.class, () ->
                ejbService.transfer(1L, 2L, new BigDecimal("100.00"))
        );

        // Verificação de que o merge não deve ser chamado se o saldo for insuficiente
        verify(em, never()).merge(any());
    }
}