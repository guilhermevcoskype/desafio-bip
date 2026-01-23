package com.example.backend.controller;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.service.BeneficioService;
import com.example.ejb.model.Beneficio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(BeneficioController.class)
class BeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BeneficioService beneficioService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Deve listar todos os benefícios ativos")
    void deveListarTodos() throws Exception {
        Beneficio beneficio = new Beneficio();
        beneficio.setId(1L);
        beneficio.setNome("Vale Transporte");
        beneficio.setAtivo(true);

        when(beneficioService.findByAtivoTrue()).thenReturn(Collections.singletonList(beneficio));

        mockMvc.perform(get("/api/beneficios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nome").value("Vale Transporte"));
    }

    @Test
    @DisplayName("Deve buscar um benefício por ID")
    void deveBuscarPorId() throws Exception {
        Beneficio beneficio = new Beneficio();
        beneficio.setId(1L);
        beneficio.setNome("Alimentação");

        when(beneficioService.findByIdAndAtivoTrue(1L)).thenReturn(beneficio);

        mockMvc.perform(get("/api/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Alimentação"));
    }

    @Test
    @DisplayName("Deve criar um benefício e retornar 201 Created")
    void deveCriarBeneficio() throws Exception {

        BeneficioDTO requestDto = new BeneficioDTO(null, "Vale Refeição", "Almoço", new BigDecimal("500.00"), true, 0L);

        Beneficio entidadeSalva = requestDto.toEntity();
        entidadeSalva.setId(1L);

        when(beneficioService.save(any(BeneficioDTO.class))).thenReturn(entidadeSalva);

        mockMvc.perform(post("/api/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Vale Refeição"));
    }

    @Test
    @DisplayName("Deve atualizar um benefício existente e retornar 200 OK")
    void deveAtualizarBeneficio() throws Exception {
        // GIVEN
        Long idUrl = 1L;
        BeneficioDTO updateDto = new BeneficioDTO(idUrl, "Novo Nome", "Nova Desc", new BigDecimal("600.00"), true, 1L);

        Beneficio entidadeAtualizada = updateDto.toEntity();
        entidadeAtualizada.setId(idUrl);

        // CORREÇÃO AQUI: O Controller chama .update() e não .save()
        when(beneficioService.update(eq(idUrl), any(BeneficioDTO.class))).thenReturn(entidadeAtualizada);

        // WHEN & THEN
        mockMvc.perform(put("/api/beneficios/{id}", idUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Novo Nome"))
                .andExpect(jsonPath("$.id").value(idUrl));
    }


    @Test
    @DisplayName("Deve excluir (inativar) um benefício")
    void deveDeletar() throws Exception {

        mockMvc.perform(delete("/api/beneficios/1"))
                .andExpect(status().isNoContent());

        // VERIFICAÇÃO: Garante que o controller realmente mandou o service deletar o ID 1
        verify(beneficioService).deleteById(1L);
    }

    @Test
    @DisplayName("Deve chamar o service com os parâmetros corretos na transferência")
    void deveTransferir() throws Exception {
        mockMvc.perform(post("/api/beneficios/transferir")
                        .param("deId", "1")
                        .param("paraId", "2")
                        .param("valor", "100.00"))
                .andExpect(status().isOk());

        // VERIFICAÇÃO: O controller realmente repassou os valores 1, 2 e 100.00 para o service?
        verify(beneficioService).transfer(1L, 2L, new BigDecimal("100.00"));
    }

    //Testando exceções

    @Test
    @DisplayName("Deve retornar 409 Conflict quando houver erro de concorrência (Locking Otimista)")
    void deveRetornar409EmCasoDeConcorrencia() throws Exception {
        Long id = 1L;
        BeneficioDTO dto = new BeneficioDTO(id, "Nome", "Desc", new BigDecimal("100"), true, 1L);

        // Simulando a exceção que o Hibernate lança quando a versão não bate
        when(beneficioService.update(eq(id), any(BeneficioDTO.class)))
                .thenThrow(new org.springframework.orm.ObjectOptimisticLockingFailureException(Beneficio.class, id));

        mockMvc.perform(put("/api/beneficios/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Este registro foi alterado por outro usuário. Por favor, recarregue os dados."))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("Deve retornar 400 Bad Request com mensagem personalizada para erro de negócio")
    void deveRetornar400ParaErroDeNegocio() throws Exception {
        Long id = 99L;
        // Simulando sua RuntimeException disparada no Service
        when(beneficioService.findByIdAndAtivoTrue(id))
                .thenThrow(new RuntimeException("Benefício não encontrado ou inativo."));

        mockMvc.perform(get("/api/beneficios/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Benefício não encontrado ou inativo."))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Deve retornar 400 Bad Request com mensagem detalhada quando o DTO for inválido")
    void deveRetornar400QuandoValidacaoFalhar() throws Exception {

        // Assumindo que o seu Record DTO tem @NotBlank no nome e @DecimalMin("0.01") no valor
        BeneficioDTO dtoInvalido = new BeneficioDTO(null, "", "Desc", new BigDecimal("-10.00"), true, 0L);

        // WHEN & THEN
        mockMvc.perform(post("/api/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoInvalido)))
                .andExpect(status().isBadRequest())
                // Verifica se o seu GlobalExceptionHandler capturou o erro e formatou a mensagem
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }
}