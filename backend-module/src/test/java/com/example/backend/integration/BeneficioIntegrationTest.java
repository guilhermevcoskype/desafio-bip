package com.example.backend.integration;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.model.Beneficio;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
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

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        // 1. Limpa os dados das tabelas
        repository.deleteAll();

        // 2. Reinicia a contagem dos IDs (Sequence) no H2
        // Isso garante que o próximo registro salvo terá o ID 1
        jdbcTemplate.execute("ALTER TABLE beneficio ALTER COLUMN id RESTART WITH 1");

        // 3. Prepara o cenário controlado
        prepararCenario();
    }

    private void prepararCenario() {
        Beneficio b1 = new Beneficio();
        b1.setNome("Beneficio A");
        b1.setDescricao("Descrição A");
        b1.setValor(new BigDecimal("1000.00"));
        b1.setAtivo(true);
        b1.setVersion(0L);

        Beneficio b2 = new Beneficio();
        b2.setNome("Beneficio B");
        b2.setDescricao("Descrição B");
        b2.setValor(new BigDecimal("500.00"));
        b2.setAtivo(true);
        b2.setVersion(0L);

        repository.saveAll(Arrays.asList(b1, b2));
    }

    @Test
    void deveValidarFluxoCompletoDeBanco() {
        // 1. Arrange: Captura o estado antes da ação
        Beneficio beneficioA = repository.findById(1L).orElseThrow();
        BigDecimal valorOriginal = beneficioA.getValor();
        Long versaoOriginal = beneficioA.getVersion();

        // 2. Act: Executa a transferência de 100.00
        restTemplate.postForEntity("/api/beneficios/transferir?deId=1&paraId=2&valor=100.00", null, Void.class);

        // 3. Assert: Valida contra o valor original capturado
        Beneficio atualizado = repository.findById(1L).get();
        BigDecimal valorEsperado = valorOriginal.subtract(new BigDecimal("100.00"));

        assertThat(atualizado.getValor()).isEqualByComparingTo(valorEsperado);
        assertThat(atualizado.getVersion()).isGreaterThan(versaoOriginal);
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