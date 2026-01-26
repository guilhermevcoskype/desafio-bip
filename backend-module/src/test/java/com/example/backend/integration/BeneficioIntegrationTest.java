package com.example.backend.integration;

import com.example.backend.dto.BeneficioDTO;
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
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class BeneficioIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        // Limpa a tabela usando SQL direto
        jdbcTemplate.execute("DELETE FROM beneficio");
        jdbcTemplate.execute("ALTER TABLE beneficio ALTER COLUMN id RESTART WITH 1");
        prepararCenario();
    }

    private void prepararCenario() {
        jdbcTemplate.execute("INSERT INTO beneficio (id, nome, descricao, valor, ativo, version) " +
                "VALUES (1, 'Beneficio A', 'Descrição A', 1000.00, true, 0)");
        jdbcTemplate.execute("INSERT INTO beneficio (id, nome, descricao, valor, ativo, version) " +
                "VALUES (2, 'Beneficio B', 'Descrição B', 500.00, true, 0)");

        jdbcTemplate.execute("ALTER TABLE beneficio ALTER COLUMN id RESTART WITH 3");
    }

    @Test
    void deveValidarFluxoCompletoDeBanco() {
        restTemplate.postForEntity("/api/beneficios/transferir?deId=1&paraId=2&valor=100.00", null, Void.class);

        // Assert: Valida via JDBC se o saldo diminuiu e a versão subiu
        Map<String, Object> resultado = jdbcTemplate.queryForMap("SELECT valor, version FROM beneficio WHERE id = 1");

        BigDecimal valorAtual = (BigDecimal) resultado.get("valor");
        Long versaoAtual = (Long) resultado.get("version");

        assertThat(valorAtual).isEqualByComparingTo(new BigDecimal("900.00"));
        assertThat(versaoAtual).isGreaterThan(0L);
    }

    @Test
    void deveTestarCRUDESoftDelete() {
        BeneficioDTO novoDto = new BeneficioDTO(null, "Novo Beneficio", "Desc", new BigDecimal("300"), true, 0L);

        ResponseEntity<BeneficioDTO> responseCreate = restTemplate.postForEntity("/api/beneficios", novoDto, BeneficioDTO.class);
        assertThat(responseCreate.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertNotNull(responseCreate.getBody());
        Long idGerado = responseCreate.getBody().id();
        assertThat(idGerado).isNotNull();

        // DELETE (Soft Delete)
        restTemplate.delete("/api/beneficios/" + idGerado);

        // VALIDAR VIA JDBC
        Boolean ativoNoBanco = jdbcTemplate.queryForObject(
                "SELECT ativo FROM beneficio WHERE id = ?", Boolean.class, idGerado);
        assertThat(ativoNoBanco).isFalse();
    }
}