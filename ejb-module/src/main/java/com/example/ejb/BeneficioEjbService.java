package com.example.ejb;

import com.example.ejb.exception.BusinessException;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;

import com.example.ejb.model.Beneficio;

@Stateless
public class BeneficioEjbService {

    @PersistenceContext
    private EntityManager em;

    // Garante o rollback em caso de erro(igual o @Transaction do jpa)
    @TransactionAttribute(TransactionAttributeType.REQUIRED)

    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Beneficio from = em.find(Beneficio.class, fromId);
        Beneficio to = em.find(Beneficio.class, toId);

        // Validação de existência E status ativo
        // Mesmo que o ID exista, se 'ativo' for false, tratamos como inválido para transferência
        if (from == null || !from.isAtivo() || to == null || !to.isAtivo()) {
            throw new BusinessException("Transferência abortada: Um dos benefícios não existe ou está inativo.");
        }
        // Validação de ids iguais
        if (from.equals(to)) {
            throw new BusinessException("Não é possível realizar uma transferência para a mesma conta.");
        }

        // Correção do Bug: Validação de Saldo
        if (from.getValor().compareTo(amount) < 0) {
            throw new BusinessException("Saldo insuficiente para transferência.");
        }

        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));

        em.merge(from);
        em.merge(to);
    }
}