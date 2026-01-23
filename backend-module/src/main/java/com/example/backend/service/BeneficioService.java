package com.example.backend.service;

import com.example.ejb.model.Beneficio;

import java.math.BigDecimal;
import java.util.List;

public interface BeneficioService {
    void transfer(Long deId, Long paraId, BigDecimal valor);
    //List<Beneficio> findAll();
    //Beneficio findById(Long id);
    //void deleteById(Long id);
    void deleteById(Long id);
    Beneficio findByIdAndAtivoTrue(Long id);
    List<Beneficio> findByAtivoTrue();
    Beneficio save(Beneficio beneficio);
}
