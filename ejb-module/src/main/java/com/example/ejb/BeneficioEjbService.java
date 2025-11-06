package com.example.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;

/**
 * Serviço EJB para operações de transferência de valores entre benefícios.
 * CORREÇÃO DO BUG: Agora valida saldo e usa Optimistic Locking
 */
@Stateless
public class BeneficioEjbService {

    @PersistenceContext
    private EntityManager em;

    /**
     * Transfere um valor de um benefício para outro.
     * 
     * CORREÇÕES APLICADAS:
     * 1. Validação de valores nulos
     * 2. Validação de saldo suficiente
     * 3. Validação de benefícios ativos
     * 4. Pessimistic Lock para evitar condições de corrida
     * 5. Validação de valor positivo
     */
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        // Validação 1: Parâmetros não podem ser nulos
        if (fromId == null || toId == null || amount == null) {
            throw new IllegalArgumentException("IDs e valor não podem ser nulos");
        }

        // Validação 2: Valor deve ser positivo
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor deve ser positivo");
        }

        // Validação 3: IDs devem ser diferentes
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Não é possível transferir para o mesmo benefício");
        }

        // CORREÇÃO DO BUG: Usar PESSIMISTIC_WRITE lock para evitar condições de corrida
        // Isso garante que ninguém mais pode alterar estes registros durante a transação
        Beneficio from = em.find(Beneficio.class, fromId, LockModeType.PESSIMISTIC_WRITE);
        Beneficio to = em.find(Beneficio.class, toId, LockModeType.PESSIMISTIC_WRITE);

        // Validação 4: Benefícios devem existir
        if (from == null) {
            throw new IllegalArgumentException("Benefício origem não encontrado: " + fromId);
        }
        if (to == null) {
            throw new IllegalArgumentException("Benefício destino não encontrado: " + toId);
        }

        // Validação 5: Benefícios devem estar ativos
        if (!from.getAtivo()) {
            throw new IllegalStateException("Benefício origem está inativo");
        }
        if (!to.getAtivo()) {
            throw new IllegalStateException("Benefício destino está inativo");
        }

        // CORREÇÃO DO BUG: Validar saldo suficiente ANTES de fazer a transferência
        if (from.getValor().compareTo(amount) < 0) {
            throw new IllegalStateException(
                String.format("Saldo insuficiente. Saldo atual: %s, Valor solicitado: %s", 
                    from.getValor(), amount)
            );
        }

        // Realizar a transferência
        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));

        // Salvar as alterações
        // O @Version da entidade fornece Optimistic Locking adicional
        em.merge(from);
        em.merge(to);
    }
}
