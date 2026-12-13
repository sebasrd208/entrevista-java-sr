package com.example.asignaciones.exception;

public class ConsultaException extends RuntimeException {
    public ConsultaException(String message, Throwable causa) {
        super(message, causa);
    }
}
