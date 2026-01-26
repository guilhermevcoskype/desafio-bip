package com.example.ejb;

import com.example.ejb.exception.BusinessException;
import com.example.ejb.model.Beneficio;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Stateless
public class BeneficioEjbService {

    @PersistenceContext
    private EntityManager em;

    /**
     * Busca todos os benefícios ativos
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS) // Leitura, não precisa de transação
    public List<Beneficio> findByAtivoTrue() {
        TypedQuery<Beneficio> query = em.createQuery(
                "SELECT b FROM Beneficio b WHERE b.ativo = true ORDER BY b.nome",
                Beneficio.class
        );
        return query.getResultList();
    }

    /**
     * Busca benefício por ID se estiver ativo
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Optional<Beneficio> findByIdAndAtivoTrue(Long id) {
        Beneficio beneficio = em.find(Beneficio.class, id);

        if (beneficio == null || !beneficio.isAtivo()) {
            return Optional.empty();
        }

        return Optional.of(beneficio);
    }

    /**
     * Salva ou atualiza um benefício
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Beneficio save(Beneficio beneficio) {
        if (beneficio.getId() == null) {
            // Novo benefício - INSERT
            if (beneficio.getVersion() == null) {
                beneficio.setVersion(0L);
            }
            if (!beneficio.isAtivo()) {
                beneficio.setAtivo(true);
            }
            em.persist(beneficio);
            return beneficio;
        } else {
            // Atualização - UPDATE
            return em.merge(beneficio);
        }
    }

    /**
     * Atualiza um benefício existente com verificação de versão
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Beneficio update(Long id, Beneficio beneficioAtualizado) {
        // Busca o benefício existente
        Beneficio existente = em.find(Beneficio.class, id);

        if (existente == null || !existente.isAtivo()) {
            throw new BusinessException("Benefício não existe ou está inativo");
        }

        // Verifica optimistic locking
        if (!beneficioAtualizado.getVersion().equals(existente.getVersion())) {
            throw new OptimisticLockException("Dados desatualizados. Por favor, recarregue a página.");
        }

        // Atualiza os campos
        existente.setNome(beneficioAtualizado.getNome());
        existente.setDescricao(beneficioAtualizado.getDescricao());
        existente.setValor(beneficioAtualizado.getValor());
        existente.setAtivo(beneficioAtualizado.isAtivo());

        // O merge incrementa a versão automaticamente
        return em.merge(existente);
    }

    /**
     * Soft delete - marca como inativo
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void deleteById(Long id) {
        Beneficio beneficio = em.find(Beneficio.class, id);

        if (beneficio == null) {
            throw new BusinessException("Benefício não encontrado");
        }

        if (!beneficio.isAtivo()) {
            throw new BusinessException("Benefício já está inativo");
        }

        beneficio.setAtivo(false);
        em.merge(beneficio);
    }

    /**
     * Verifica se benefício existe e está ativo
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public boolean existsByIdAndAtivoTrue(Long id) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(b) FROM Beneficio b WHERE b.id = :id AND b.ativo = true",
                Long.class
        );
        query.setParameter("id", id);
        return query.getSingleResult() > 0;
    }

    /**
     * Transfere valor entre benefícios com validações e rollback automático
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        // Validação de valor
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Valor deve ser positivo");
        }

        // Busca os benefícios
        Beneficio from = em.find(Beneficio.class, fromId);
        Beneficio to = em.find(Beneficio.class, toId);

        // Validação de existência e status ativo
        if (from == null || !from.isAtivo()) {
            throw new BusinessException("Benefício de origem não existe ou está inativo");
        }

        if (to == null || !to.isAtivo()) {
            throw new BusinessException("Benefício de destino não existe ou está inativo");
        }

        // Validação de IDs iguais
        if (fromId.equals(toId)) {
            throw new BusinessException("Não é possível transferir para o mesmo benefício");
        }

        // Validação de saldo
        if (from.getValor().compareTo(amount) < 0) {
            throw new BusinessException("Saldo insuficiente para transferência");
        }

        // Realiza a transferência
        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));

        // Persiste as mudanças
        em.merge(from);
        em.merge(to);

    }
}