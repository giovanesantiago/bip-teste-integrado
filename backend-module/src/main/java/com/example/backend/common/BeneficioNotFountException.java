package com.example.backend.common;

public class BeneficioNotFountException extends RuntimeException {
    public BeneficioNotFountException() {
    }

    public BeneficioNotFountException(String message) {
        super(message);
    }
}
