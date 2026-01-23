package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.BeneficioEjbService;
import com.example.ejb.model.Beneficio;
import jakarta.persistence.EntityNotFoundException;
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
    public Beneficio save(BeneficioDTO beneficioDTO) {
        Beneficio beneficio = beneficioDTO.toEntity();
        if (beneficio.getId() != null) {
            // Se for um update, verifica se ele existe
            this.findByIdAndAtivoTrue(beneficio.getId());
        } else {
            beneficio.setAtivo(true);
            beneficio.setVersion(0L);
        }
        return repository.save(beneficio);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Beneficio beneficio = this.findByIdAndAtivoTrue(id);
        beneficio.setAtivo(false);
        repository.save(beneficio);
    }

    @Override
    @Transactional
    public Beneficio update(Long id, BeneficioDTO dto) {
        // 1. Busca o cara que já está no banco (attached)
        Beneficio existente = this.findByIdAndAtivoTrue(id);

        // 2. O Hibernate exige que a versão enviada seja IGUAL à do banco
        if (dto.version() != existente.getVersion()) {
            throw new RuntimeException("Dados desatualizados. Por favor, recarregue a página.");
        }

        // 3. Atualiza apenas os campos permitidos
        existente.setNome(dto.nome());
        existente.setDescricao(dto.descricao());
        existente.setValor(dto.valor());
        existente.setAtivo(dto.ativo());

        // 4. Salva (O Hibernate incrementará o version automaticamente aqui)
        return repository.save(existente);
    }

    @Override
    @Transactional
    public void transfer(Long from, Long to, BigDecimal valor) {

        // Validação: Impedir transferência de/para inativos
        if (!repository.existsByIdAndAtivoTrue(from) || !repository.existsByIdAndAtivoTrue(to)) {
            throw new RuntimeException("Transferência abortada: Um dos benefícios está inativo.");
        }

        // Agora sim chama o EJB com segurança
        ejbService.transfer(from, to, valor);
    }
}