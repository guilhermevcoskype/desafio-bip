package com.example.backend.service;

import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.BeneficioEjbService;
import com.example.ejb.model.Beneficio;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
public class BeneficioServiceImpl implements BeneficioService {

    private final BeneficioEjbService ejbService;
    private final BeneficioRepository repository;

    @Override
    public List<Beneficio> findByAtivoTrue() {
        return repository.findByAtivoTrue();
    }

    @Override
    public Beneficio findByIdAndAtivoTrue(Long id) {
        return repository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Benefício não encontrado ou inativo."));
    }

    @Override
    @Transactional // Garante o commit ou rollback
    public Beneficio save(Beneficio beneficio) {
        // Regra de negócio: todo benefício novo nasce ativo
        if (beneficio.getId() == null) {
            beneficio.setAtivo(true);
        }
        return repository.save(beneficio);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Beneficio beneficio = repository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Benefício não encontrado"));
        beneficio.setAtivo(false);
        repository.save(beneficio);
    }

    @Override
    @Transactional
    public void transfer(Long from, Long to, BigDecimal valor) {

        // VALIDAÇÃO CRÍTICA: Impedir transferência de/para inativos
        if (!repository.existsByIdAndAtivoTrue(from) || !repository.existsByIdAndAtivoTrue(to)) {
            throw new RuntimeException("Transferência abortada: Um dos benefícios está inativo.");
        }

        // Agora sim chama o EJB com segurança
        ejbService.transfer(from, to, valor);
    }
}