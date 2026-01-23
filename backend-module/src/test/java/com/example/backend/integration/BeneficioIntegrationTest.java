package com.example.backend.integration;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.model.Beneficio;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class BeneficioIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BeneficioRepository repository;

    @Test
    void deveValidarFluxoCompletoDeBanco() {
        // 1. Validar se o SEED.SQL funcionou
        Optional<Beneficio> beneficioA = repository.findById(1L);
        assertThat(beneficioA).isPresent();

        // 2. Testar Transferência via API
        restTemplate.postForEntity("/api/beneficios/transferir?deId=1&paraId=2&valor=100.00", null, Void.class);

        // 3. Validar se o SALDO e a VERSION mudaram
        Beneficio atualizado = repository.findById(1L).get();
        assertThat(atualizado.getValor()).isEqualByComparingTo("900.00");
        assertThat(atualizado.getVersion()).isNotEqualByComparingTo(beneficioA.get().getVersion());
    }

    @Test
    void deveTestarCRUDESoftDelete() {
        // CREATE usando DTO (como o Controller agora exige @RequestBody BeneficioDTO)
        BeneficioDTO novoDto = new BeneficioDTO(null, "Novo Beneficio", "Desc", new BigDecimal("300.00"), true, 0L);

        ResponseEntity<BeneficioDTO> responseCreate = restTemplate.postForEntity("/api/beneficios", novoDto, BeneficioDTO.class);
        assertThat(responseCreate.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertNotNull(responseCreate.getBody());
        Long idGerado = responseCreate.getBody().id();

        // DELETE (Soft Delete)
        restTemplate.delete("/api/beneficios/" + idGerado);

        // VALIDAR: O registro ainda existe no banco, mas ATIVO deve ser FALSE
        Beneficio noBanco = repository.findById(idGerado).get();
        assertThat(noBanco.isAtivo()).isFalse();

        // VALIDAR: Não deve aparecer na listagem findByAtivoTrue
        ResponseEntity<BeneficioDTO[]> responseList = restTemplate.getForEntity("/api/beneficios", BeneficioDTO[].class);
        Assertions.assertNotNull(responseList.getBody());
        boolean existeNaLista = Arrays.stream(responseList.getBody())
                .anyMatch(b -> b.id().equals(idGerado));
        assertThat(existeNaLista).isFalse();
    }
}