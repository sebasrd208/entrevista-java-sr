package com.example.asignaciones.exception;

import java.util.Map;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.dao.DataAccessException;
import org.springframework.validation.BindingResult;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import org.springframework.web.bind.MethodArgumentNotValidException;

public class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void validationHandler_debeRetornarBadRequest() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult = mock(BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);

        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("request", "nombre", "Nombre obligatorio"),
                new FieldError("request", "correo", "Correo inválido")
        ));

        ResponseEntity<?> response =
                handler.validationHandler(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals(400, body.get("status"));
        assertEquals("Bad Request", body.get("error"));

        Map<?, ?> errores =
                assertInstanceOf(Map.class, body.get("message"));

        assertEquals("Nombre obligatorio", errores.get("nombre"));
        assertEquals("Correo inválido", errores.get("correo"));
    }

    @Test
    void validationHandler_debeManejarListaVacia() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult = mock(BindingResult.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());

        ResponseEntity<?> response =
                handler.validationHandler(exception);

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        Map<?, ?> errores =
                assertInstanceOf(Map.class, body.get("message"));

        assertEquals(0, errores.size());
    }

    @Test
    void handlerDataAccess_debeRetornarBadRequest() {

        DataAccessException exception =
                new DataAccessException("Error de Oracle") {};

        ResponseEntity<?> response =
                handler.handlerDataAccess(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals(400, body.get("status"));
        assertEquals("Bad Request", body.get("error"));
        assertEquals("Error de Oracle", body.get("message"));
        assertTrue(body.containsKey("timestamp"));
    }

    @Test
    void handlerDataAccess_debeObtenerCausaMasProfunda() {

        Exception causa = new Exception("ORA-00001: error de integridad");

        DataAccessException exception =
                new DataAccessException("Error de acceso a datos", causa) {};

        ResponseEntity<?> response =
                handler.handlerDataAccess(exception);

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals(
                "ORA-00001: error de integridad",
                body.get("message")
        );
    }

    @Test
    void handlerDataAccess_debeUsarMensajeOriginalSiCausaNoTieneMensaje() {

        Exception causa = new Exception();

        DataAccessException exception =
                new DataAccessException("Error original", causa) {};

        ResponseEntity<?> response =
                handler.handlerDataAccess(exception);

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals("Error original", body.get("message"));
    }

    @Test
    void handlerDataAccess_debeUsarMensajeOriginalCuandoCausaEstaVacia() {

        Exception causa = new Exception("   ");

        DataAccessException exception =
                new DataAccessException("Error original", causa) {};

        ResponseEntity<?> response =
                handler.handlerDataAccess(exception);

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals("Error original", body.get("message"));
    }

    @Test
    void handlerDataAccess_debeUsarMensajePredeterminadoCuandoMensajeEstaVacio() {

        DataAccessException exception =
                new DataAccessException("   ") {};

        ResponseEntity<?> response =
                handler.handlerDataAccess(exception);

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals("Error no especificado", body.get("message"));
    }

    @Test
    void handlerDataAccess_debeUsarMensajePredeterminado() {

        DataAccessException exception =
                new DataAccessException(null) {};

        ResponseEntity<?> response =
                handler.handlerDataAccess(exception);

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals("Error no especificado", body.get("message"));
    }

    @Test
    void handlerDataAccess_debeConservarSoloPrimeraLinea() {

        DataAccessException exception =
                new DataAccessException(
                        "Error de Oracle\nDetalle adicional"
                ) {};

        ResponseEntity<?> response =
                handler.handlerDataAccess(exception);

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals("Error de Oracle", body.get("message"));
    }

    @Test
    void handlerDataAccess_debeEliminarEspaciosDePrimeraLinea() {

        DataAccessException exception =
                new DataAccessException(
                        "  Error de Oracle  \nDetalle adicional"
                ) {};

        ResponseEntity<?> response =
                handler.handlerDataAccess(exception);

        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());

        assertEquals("Error de Oracle", body.get("message"));
    }
}

