package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;
import com.example.ejb.model.Beneficio;

import java.math.BigDecimal;
import java.util.List;

public interface BeneficioService {
    void transfer(Long deId, Long paraId, BigDecimal valor);

    void deleteById(Long id);

    Beneficio findByIdAndAtivoTrue(Long id);

    List<Beneficio> findByAtivoTrue();

    Beneficio save(BeneficioDTO beneficioDTO);

    Beneficio update(Long id, BeneficioDTO beneficioDTO);
}
