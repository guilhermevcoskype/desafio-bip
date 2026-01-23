package com.example.ejb;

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

    @TransactionAttribute(TransactionAttributeType.REQUIRED) // Garante o rollback em caso de erro
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Beneficio from = em.find(Beneficio.class, fromId);
        Beneficio to = em.find(Beneficio.class, toId);

        if (from == null || to == null) {
            throw new IllegalArgumentException("IDs de benefício inválidos.");
        }

        // Correção do Bug: Validação de Saldo
        if (from.getValor().compareTo(amount) < 0) {
            throw new RuntimeException("Saldo insuficiente para transferência.");
        }

        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));

        // O JPA usará o campo @Version para evitar Lost Updates
        em.merge(from);
        em.merge(to);
    }
}