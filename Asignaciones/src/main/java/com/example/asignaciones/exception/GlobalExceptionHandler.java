package com.example.asignaciones.exception;

import java.util.Map;
import java.util.HashMap;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validationHandler(
            MethodArgumentNotValidException e) {

        Map<String, String> errores = new HashMap<>();

        e.getBindingResult().getFieldErrors().forEach(error ->{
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