package com.example.backend.repository;

import com.example.backend.model.Beneficio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório JPA para Beneficio
 * O Spring Data JPA cria automaticamente as operações CRUD
 */
@Repository
public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {
}
