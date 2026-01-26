package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;
import com.example.ejb.BeneficioEjbService;
import com.example.ejb.model.Beneficio;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
public class BeneficioServiceImpl implements BeneficioService {

    private final BeneficioEjbService ejbService;

    @Override
    public List<Beneficio> findByAtivoTrue() {
        return ejbService.findByAtivoTrue();
    }

    @Override
    public Beneficio findByIdAndAtivoTrue(Long id) {
        return ejbService.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Benefício não encontrado ou inativo"));
    }

    @Override
    @Transactional // Garante o commit ou rollback
    public Beneficio save(BeneficioDTO beneficioDTO) {
        Beneficio beneficio = beneficioDTO.toEntity();
        return ejbService.save(beneficio);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        ejbService.deleteById(id);
    }

    @Override
    @Transactional
    public Beneficio update(Long id, BeneficioDTO dto) {
        Beneficio beneficioAtualizado = dto.toEntity();
        beneficioAtualizado.setId(id); // Garante que está atualizando o ID correto

        return ejbService.update(id, beneficioAtualizado);
    }

    @Override
    @Transactional
    public void transfer(Long from, Long to, BigDecimal valor) {
        // Realizar a transferencia
        ejbService.transfer(from, to, valor);
    }
}