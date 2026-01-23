package com.example.backend.controller;

import com.example.backend.service.BeneficioService;
import com.example.ejb.model.Beneficio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BeneficioController.class)
class BeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BeneficioService beneficioService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveListarTodos() throws Exception {
        when(beneficioService.findByAtivoTrue()).thenReturn(Arrays.asList(new Beneficio()));

        mockMvc.perform(get("/api/beneficios"))
                .andExpect(status().isOk());
    }

    @Test
    void deveCriarNovoComSucesso() throws Exception {
        Beneficio beneficio = new Beneficio();
        beneficio.setNome("Vale Transporte");
        beneficio.setValor(new BigDecimal("250.00"));

        mockMvc.perform(post("/api/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(beneficio)))
                .andExpect(status().isCreated()); // Ou .isCreated() se você mudar o Controller

        verify(beneficioService).save(any(Beneficio.class));
    }

    @Test
    void deveDeletarBeneficio() throws Exception {
        mockMvc.perform(delete("/api/beneficios/1"))
                .andExpect(status().isNoContent());

        verify(beneficioService).deleteById(1L);
    }
}