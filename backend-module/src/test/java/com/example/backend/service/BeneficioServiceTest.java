package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;
import com.example.ejb.BeneficioEjbService;
import com.example.ejb.model.Beneficio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioServiceTest {

    @Mock
    private BeneficioEjbService ejbService;

    @InjectMocks
    private BeneficioServiceImpl service;

    @Test
    @DisplayName("Deve chamar EJB ao transferir")
    void deveChamarEjbAoTransferir() {
        BigDecimal valor = new BigDecimal("100.00");
        service.transfer(1L, 2L, valor);
        verify(ejbService, times(1)).transfer(1L, 2L, valor);
    }

    @Test
    @DisplayName("Deve chamar deleteById do EJB diretamente")
    void deveInativarBeneficio() {
        service.deleteById(1L);
        // Agora o ServiceImpl apenas repassa o ID para o EJB
        verify(ejbService).deleteById(1L);
    }

    @Test
    @DisplayName("Deve converter DTO e chamar update do EJB")
    void deveAtualizarComSucesso() {
        Long id = 1L;
        BeneficioDTO dto = new BeneficioDTO(id, "Nome Novo", "Desc", new BigDecimal("100"), true, 5L);

        // Simulando o retorno do EJB
        Beneficio mockRetorno = new Beneficio();
        mockRetorno.setNome("Nome Novo");
        when(ejbService.update(eq(id), any(Beneficio.class))).thenReturn(mockRetorno);

        Beneficio resultado = service.update(id, dto);

        assertEquals("Nome Novo", resultado.getNome());
        // Verifica se o EJB recebeu o ID correto e algum objeto Beneficio
        verify(ejbService).update(eq(id), any(Beneficio.class));
    }

    @Test
    @DisplayName("Deve lançar RuntimeException se o EJB lançar exceção de negócio")
    void deveRepassarExcecaoDoEjb() {
        Long id = 1L;
        BeneficioDTO dto = new BeneficioDTO(id, "Nome", "Desc", new BigDecimal("100"), true, 5L);

        // Simulando o EJB lançando erro (ex: erro de versão/locking)
        doThrow(new jakarta.persistence.OptimisticLockException("Erro"))
                .when(ejbService).update(eq(id), any(Beneficio.class));

        assertThrows(RuntimeException.class, () -> service.update(id, dto));
    }
}