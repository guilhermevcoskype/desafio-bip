package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.BeneficioEjbService;
import com.example.ejb.model.Beneficio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioServiceTest {

    @Mock
    private BeneficioEjbService ejbService;

    @Mock
    private BeneficioRepository repository; // Adicionado para simular validações de ativo

    @InjectMocks
    private BeneficioServiceImpl service;

    @Test
    @DisplayName("Deve chamar EJB ao transferir quando ambos benefícios estão ativos")
    void deveChamarEjbAoTransferir() {
        BigDecimal valor = new BigDecimal("100.00");

        // Configura o mock para passar na validação de segurança
        when(repository.existsByIdAndAtivoTrue(1L)).thenReturn(true);
        when(repository.existsByIdAndAtivoTrue(2L)).thenReturn(true);

        service.transfer(1L, 2L, valor);

        verify(ejbService, times(1)).transfer(1L, 2L, valor);
    }

    @Test
    @DisplayName("Deve lançar exceção se um dos benefícios estiver inativo")
    void deveFalharAoTransferirInativo() {
        when(repository.existsByIdAndAtivoTrue(1L)).thenReturn(true);
        when(repository.existsByIdAndAtivoTrue(2L)).thenReturn(false); // ID 2 inativo

        assertThrows(RuntimeException.class, () ->
                service.transfer(1L, 2L, new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("Deve inativar benefício (Soft Delete)")
    void deveInativarBeneficio() {
        Beneficio beneficio = new Beneficio();
        beneficio.setId(1L);
        beneficio.setAtivo(true);

        // Simula busca e salvamento
        when(repository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(beneficio));

        service.deleteById(1L);

        assertFalse(beneficio.isAtivo()); // Verifica se o estado mudou
        verify(repository).save(beneficio); // Verifica se o save foi chamado para persistir a inativação
    }

    @Test
    @DisplayName("Deve atualizar benefício com sucesso quando a versão coincide")
    void deveAtualizarComSucesso() {
        Long id = 1L;
        Beneficio existente = new Beneficio();
        existente.setId(id);
        existente.setVersion(5L); // Versão atual no banco

        BeneficioDTO dto = new BeneficioDTO(id, "Nome Novo", "Desc", new BigDecimal("100"), true, 5L);

        when(repository.findByIdAndAtivoTrue(id)).thenReturn(Optional.of(existente));
        when(repository.save(any(Beneficio.class))).thenReturn(existente);

        Beneficio resultado = service.update(id, dto);

        assertEquals("Nome Novo", resultado.getNome());
        verify(repository).save(existente);
    }

    @Test
    @DisplayName("Deve lançar exceção quando a versão do DTO é diferente da do banco")
    void deveLancarExcecaoVersaoDiferente() {
        Long id = 1L;
        Beneficio existente = new Beneficio();
        existente.setId(id);
        existente.setVersion(10L); // Versão no banco é 10

        BeneficioDTO dto = new BeneficioDTO(id, "Nome", "Desc", new BigDecimal("100"), true, 5L); // Front enviou 5

        when(repository.findByIdAndAtivoTrue(id)).thenReturn(Optional.of(existente));

        assertThrows(RuntimeException.class, () -> service.update(id, dto));
    }
}