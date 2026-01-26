package com.example.ejb;

import com.example.ejb.exception.BusinessException;
import com.example.ejb.model.Beneficio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioEjbServiceTest {

    @Mock
    private EntityManager em;

    @InjectMocks
    private BeneficioEjbService ejbService;

    @Test
    @DisplayName("Deve realizar transferência com sucesso")
    void deveTransferirComSucesso() {
        Beneficio origem = criarBeneficio(1L, "VR", 500.00, 1L);
        Beneficio destino = criarBeneficio(2L, "VA", 100.00, 1L);

        when(em.find(Beneficio.class, 1L)).thenReturn(origem);
        when(em.find(Beneficio.class, 2L)).thenReturn(destino);

        ejbService.transfer(1L, 2L, new BigDecimal("200.00"));

        assertEquals(new BigDecimal("300.00"), origem.getValor());
        assertEquals(new BigDecimal("300.00"), destino.getValor());
        verify(em, times(2)).merge(any(Beneficio.class));
    }

    @Test
    @DisplayName("Deve lançar exceção quando o saldo for insuficiente")
    void deveLancarExcecaoSaldoInsuficiente() {
        Beneficio origem = criarBeneficio(1L, "VR", 50.00, 1L);
        Beneficio destino = criarBeneficio(2L, "VA", 100.00, 1L);

        when(em.find(Beneficio.class, 1L)).thenReturn(origem);
        when(em.find(Beneficio.class, 2L)).thenReturn(destino);

        assertThrows(BusinessException.class, () ->
                ejbService.transfer(1L, 2L, new BigDecimal("100.00"))
        );
        verify(em, never()).merge(any());
    }

    @Test
    @DisplayName("Deve impedir transferência para o mesmo ID")
    void deveLancarExcecaoMesmoId() {
        Beneficio origem = criarBeneficio(1L, "VR", 500.00, 1L);
        when(em.find(Beneficio.class, 1L)).thenReturn(origem);

        assertThrows(BusinessException.class, () ->
                ejbService.transfer(1L, 1L, new BigDecimal("50.00"))
        );

        verify(em, never()).merge(any());
    }

    @Test
    @DisplayName("Deve lançar OptimisticLockException quando versões forem diferentes no update")
    void deveLancarErroLockOtimista() {
        Beneficio existente = criarBeneficio(1L, "VR", 500.00, 1L); // Versão 1 no banco
        Beneficio desatualizado = criarBeneficio(1L, "VR", 600.00, 0L); // Usuário tenta salvar com versão 0

        when(em.find(Beneficio.class, 1L)).thenReturn(existente);

        assertThrows(OptimisticLockException.class, () ->
                ejbService.update(1L, desatualizado)
        );

        verify(em, never()).merge(any());

    }

    @Test
    @DisplayName("Deve realizar Soft Delete alterando atributo ativo para false")
    void deveRealizarSoftDelete() {
        Beneficio beneficio = criarBeneficio(1L, "VA", 200.00, 1L);
        when(em.find(Beneficio.class, 1L)).thenReturn(beneficio);

        ejbService.deleteById(1L);

        assertFalse(beneficio.isAtivo());
        verify(em).merge(beneficio);
    }

    @Test
    @DisplayName("Deve persistir novo benefício com versão inicial zero")
    void devePersistirNovoBeneficio() {
        Beneficio novo = new Beneficio();
        novo.setNome("Auxílio Creche");
        novo.setValor(new BigDecimal("300.00"));

        ejbService.save(novo);

        assertEquals(0L, novo.getVersion());
        assertTrue(novo.isAtivo());
        verify(em).persist(novo);
    }

    @Test
    void deveLancarExcecaoQuandoUmBeneficioNulo() {

        Beneficio origem = new Beneficio();
        origem.setId(1L);
        origem.setNome("Conta Origem");
        origem.setValor(new BigDecimal("50.00"));

        Beneficio destino = new Beneficio();
        destino.setId(2L);
        destino.setValor(new BigDecimal("100.00"));

        when(em.find(Beneficio.class, 1L)).thenReturn(origem);

        // Assegurar de que a exceção é lançada
        assertThrows(BusinessException.class, () ->
                ejbService.transfer(1L, 1L, new BigDecimal("100.00"))
        );

        // Verificação de que o merge não deve ser chamado se o saldo for insuficiente
        verify(em, never()).merge(any());
    }

    @Test
    void deveLancarExcecaoQuandoUmBeneficioInativo() {

        Beneficio origem = new Beneficio();
        origem.setId(1L);
        origem.setNome("Conta Origem");
        origem.setValor(new BigDecimal("50.00"));
        origem.setAtivo(false);

        Beneficio destino = new Beneficio();
        destino.setId(2L);
        destino.setValor(new BigDecimal("100.00"));

        when(em.find(Beneficio.class, 1L)).thenReturn(origem);
        when(em.find(Beneficio.class, 2L)).thenReturn(destino);

        // Assegurar de que a exceção é lançada
        assertThrows(BusinessException.class, () ->
                ejbService.transfer(1L, 2L, new BigDecimal("100.00"))
        );

        // Verificação de que o merge não deve ser chamado se o saldo for insuficiente
        verify(em, never()).merge(any());
    }

    // Helper para criar objetos de teste rapidamente
    private Beneficio criarBeneficio(Long id, String nome, double valor, Long versao) {
        Beneficio b = new Beneficio();
        b.setId(id);
        b.setNome(nome);
        b.setValor(BigDecimal.valueOf(valor));
        b.setAtivo(true);
        b.setVersion(versao);
        return b;
    }
}