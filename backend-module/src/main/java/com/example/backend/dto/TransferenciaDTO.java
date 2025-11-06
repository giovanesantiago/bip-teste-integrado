package com.example.backend.dto;

import java.math.BigDecimal;

/**
 * DTO para transferência de valores entre benefícios
 */
public record TransferenciaDTO( Long origemId,
         Long destinoId,
         BigDecimal valor) {


}
