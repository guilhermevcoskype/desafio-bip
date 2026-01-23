package com.example.backend.integration;

import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.model.Beneficio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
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
        // 1. Validar se o SEED.SQL funcionou (Beneficio A deve existir)
        Optional<Beneficio> beneficioA = repository.findById(1L);
        assertThat(beneficioA).isPresent();
        assertThat(beneficioA.get().getNome()).isEqualTo("Beneficio A");

        // 2. Testar Transferência via API
        restTemplate.postForEntity("/api/beneficios/transferir?deId=1&paraId=2&valor=100.00", null, Void.class);

        // 3. Validar se o SALDO e a VERSION mudaram (Locking Otimista)
        Beneficio atualizado = repository.findById(1L).get();
        assertThat(atualizado.getValor()).isEqualByComparingTo("900.00");
        assertThat(atualizado.getVersion()).isGreaterThan(0L);
    }

    @Test
    void deveTestarCRUD() {
        // Teste de criação
        Beneficio b = new Beneficio();
        b.setNome("Novo Beneficio");
        b.setValor(new BigDecimal("300.00"));
        b.setAtivo(true);

        ResponseEntity<Beneficio> response = restTemplate.postForEntity("/api/beneficios", b, Beneficio.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getId()).isNotNull();
    }
}