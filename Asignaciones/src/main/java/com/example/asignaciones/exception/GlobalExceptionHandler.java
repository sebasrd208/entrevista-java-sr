package com.example.asignaciones.exception;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validationHandler(
            MethodArgumentNotValidException e) {

        Map<String, String> errores = new HashMap<>();

        e.getBindingResult().getFieldErrors().forEach(error -> {
            errores.put(error.getField(), error.getDefaultMessage());
            log.error(error.getDefaultMessage());
        });

        return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "error", "Bad Request",
                "message", errores
        ));
    }

    @ExceptionHandler(RegistroException.class)
    public ResponseEntity<?> handlerRegistro(RegistroException e) {
        return crearRespuesta(e, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConsultaException.class)
    public ResponseEntity<?> handlerConsulta(ConsultaException e) {
        return crearRespuesta(e, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<?> handlerDataAccess(DataAccessException e) {
        return crearRespuesta(e, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handlerIllegalArgument(
            IllegalArgumentException e) {

        return crearRespuesta(e, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<?> handlerNotFound(
            EntityNotFoundException e) {

        return crearRespuesta(e, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handlerGeneral(Exception e) {

        return crearRespuesta(e, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<?> crearRespuesta(Exception e, HttpStatus status) {
        Throwable causa = e;
        while (causa.getCause() != null) {
            causa = causa.getCause();
        }

        String mensaje = causa.getMessage();
        if (mensaje == null || mensaje.isBlank()) {
            mensaje = e.getMessage();
        }

        if (mensaje == null || mensaje.isBlank()) {
            mensaje = "Error no especificado";
        }

        mensaje = mensaje.lines().findFirst().orElse("").trim();

        log.error(mensaje);
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", mensaje
        ));
    }
}