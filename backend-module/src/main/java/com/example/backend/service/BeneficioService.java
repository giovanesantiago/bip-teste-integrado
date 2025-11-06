package com.example.backend.service;

import com.example.backend.common.BeneficioException;
import com.example.backend.common.BeneficioNotFountException;
import com.example.backend.common.TransferenciaException;
import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.model.Beneficio;
import com.example.backend.repository.BeneficioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Serviço que contém a lógica de negócio para Benefícios
 */
@Service
public class BeneficioService {

    @Autowired
    private BeneficioRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Lista todos os benefícios
     */
    public List<Beneficio> listarTodos() {
        return repository.findAll();
    }

    /**
     * Busca um benefício por ID
     */
    public Beneficio buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BeneficioException("Benefício não encontrado: " + id));
    }

    /**
     * Cria um novo benefício
     */
    @Transactional
    public BeneficioDTO criar(@Valid BeneficioDTO beneficioDTO) {
        if (beneficioDTO.valor() == null || beneficioDTO.valor().compareTo(BigDecimal.ZERO) < 0) {
            throw new BeneficioException("Valor deve ser positivo");
        }
        Beneficio beneficio = repository.save(beneficioDTO.forEntity());
        return beneficio.forDTO();
    }

    /**
     * Atualiza um benefício existente
     */
    @Transactional
    public Beneficio atualizar(Long id, Beneficio beneficioAtualizado) {
        Beneficio beneficio = buscarPorId(id);
        
        if (beneficioAtualizado.getNome() != null) {
            beneficio.setNome(beneficioAtualizado.getNome());
        }
        if (beneficioAtualizado.getDescricao() != null) {
            beneficio.setDescricao(beneficioAtualizado.getDescricao());
        }
        if (beneficioAtualizado.getValor() != null) {
            beneficio.setValor(beneficioAtualizado.getValor());
        }
        if (beneficioAtualizado.getAtivo() != null) {
            beneficio.setAtivo(beneficioAtualizado.getAtivo());
        }
        
        return repository.save(beneficio);
    }

    /**
     * Deleta um benefício (soft delete - marca como inativo)
     */
    @Transactional
    public void deletar(Long id) {
        Beneficio beneficio = buscarPorId(id);
        beneficio.setAtivo(false);
        repository.save(beneficio);
    }

    /**
     * Realiza transferência de valor entre benefícios
     * Esta é a implementação da mesma lógica do EJB
     */
    @Transactional
    public void transferir(TransferenciaDTO dto) {
        // Validações básicas
        if (dto.origemId() == null || dto.destinoId() == null || dto.valor() == null) {
            throw new TransferenciaException("IDs e valor não podem ser nulos");
        }

        if (dto.valor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new TransferenciaException("Valor deve ser positivo");
        }

        if (dto.origemId().equals(dto.destinoId())) {
            throw new TransferenciaException("Não é possível transferir para o mesmo benefício");
        }

        // Buscar com lock pessimista para evitar condições de corrida
        Beneficio origem = entityManager.find(Beneficio.class, dto.origemId(), 
                                             LockModeType.PESSIMISTIC_WRITE);
        Beneficio destino = entityManager.find(Beneficio.class, dto.destinoId(), 
                                              LockModeType.PESSIMISTIC_WRITE);

        // Validar existência
        if (origem == null) {
            throw new BeneficioNotFountException("Benefício origem não encontrado: " + dto.origemId());
        }
        if (destino == null) {
            throw new BeneficioNotFountException("Benefício destino não encontrado: " + dto.destinoId());
        }

        // Validar se estão ativos
        if (!origem.getAtivo()) {
            throw new TransferenciaException("Benefício origem está inativo");
        }
        if (!destino.getAtivo()) {
            throw new TransferenciaException("Benefício destino está inativo");
        }

        // Validar saldo suficiente
        if (origem.getValor().compareTo(dto.valor()) < 0) {
            throw new TransferenciaException(
                String.format("Saldo insuficiente. Saldo atual: %s, Valor solicitado: %s",
                    origem.getValor(), dto.valor())
            );
        }

        // Realizar a transferência
        origem.setValor(origem.getValor().subtract(dto.valor()));
        destino.setValor(destino.getValor().add(dto.valor()));

        // Salvar alterações
        entityManager.merge(origem);
        entityManager.merge(destino);
    }
}
