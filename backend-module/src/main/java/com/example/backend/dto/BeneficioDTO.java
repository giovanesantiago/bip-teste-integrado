package com.example.backend.dto;

import com.example.backend.model.Beneficio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record BeneficioDTO(
        @NotBlank(message = "Campo nome precisa ser preenchido")
        @Pattern(regexp = "^[^<>]*$", message = "Nome contém caracteres inválidos")
        String nome,
        @Pattern(regexp = "^[^<>]*$", message = "Nome contém caracteres inválidos")
        String descricao,
        BigDecimal valor) {

    public Beneficio forEntity(){
        return new Beneficio(nome, descricao, valor);
    }
}
