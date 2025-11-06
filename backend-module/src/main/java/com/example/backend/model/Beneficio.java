package com.example.backend.model;

import com.example.backend.dto.BeneficioDTO;
import jakarta.persistence.*;
import java.math.BigDecimal;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade JPA que representa um Benefício
 */
@Entity @Getter @Setter @AllArgsConstructor @NoArgsConstructor
@Table(name = "beneficio")
public class Beneficio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 255)
    @Pattern(regexp = "^[^<>]*$", message = "Nome contém caracteres inválidos")
    private String descricao;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Version // Optimistic Locking
    private Long version;

    public Beneficio(String nome, String descricao, BigDecimal valor) {
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.ativo = true;
    }

    public BeneficioDTO forDTO(){
       return new BeneficioDTO(nome, descricao, valor);
    }
}
