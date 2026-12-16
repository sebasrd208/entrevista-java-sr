package com.example.apigateway.controller;

import java.util.Map;
import java.util.List;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doReturn;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.mockito.Mockito.anyCollection;
import com.example.apigateway.service.JWTService;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import com.example.apigateway.entity.JWTRequestDTO;
import static org.mockito.Mockito.verifyNoInteractions;
import org.springframework.security.core.Authentication;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private JWTService jwtService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthController authController;

    private JWTRequestDTO request;

    @BeforeEach
    void setUp() {
        request = new JWTRequestDTO();
    }

    @Test
    void generarToken_DebeRechazarRutaNoPermitida() {

        request.setMethod("GET");
        request.setPath("/usuarios/123");

        ResponseEntity<?> response =
                authController.generarToken(request, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verifyNoInteractions(jwtService);
    }

    @Test
    void generarToken_DebeRechazarMetodoNoPermitido() {

        request.setMethod("OPTIONS");
        request.setPath("/ordenes/123");

        ResponseEntity<?> response =
                authController.generarToken(request, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verifyNoInteractions(jwtService);
    }

    @Test
    void generarToken_DebePermitirGETAUsuario() {

        request.setMethod("GET");
        request.setPath("/ordenes/123");

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_USER")
        )).when(authentication).getAuthorities();

        when(authentication.getName()).thenReturn("sebas");

        when(jwtService.generateToken(
                eq("sebas"), anyCollection(), eq("GET"), eq("/ordenes/123")
        )).thenReturn("token-generado");

        ResponseEntity<?> response =
                authController.generarToken(request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        Map<?, ?> body = (Map<?, ?>) response.getBody();

        assertEquals("token-generado", body.get("token"));
        assertEquals("Bearer", body.get("tokenType"));
        assertEquals(300, body.get("expiresIn"));

        verify(jwtService).generateToken(
                eq("sebas"), anyCollection(), eq("GET"), eq("/ordenes/123")
        );
    }

    @Test
    void generarToken_DebeRechazarPOSTAUsuario() {

        request.setMethod("POST");
        request.setPath("/ordenes/123");

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_USER")
        )).when(authentication).getAuthorities();

        ResponseEntity<?> response =
                authController.generarToken(request, authentication);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

        verifyNoInteractions(jwtService);
    }


    @Test
    void generarToken_DebePermitirPOSTAAdministrador() {

        request.setMethod("POST");
        request.setPath("/ordenes/123");

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        )).when(authentication).getAuthorities();

        when(authentication.getName()).thenReturn("admin");

        when(jwtService.generateToken(
                eq("admin"), anyCollection(), eq("POST"), eq("/ordenes/123")
        )).thenReturn("token-admin");

        ResponseEntity<?> response =
                authController.generarToken(request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        Map<?, ?> body = (Map<?, ?>) response.getBody();

        assertEquals("token-admin", body.get("token"));
        assertEquals("Bearer", body.get("tokenType"));
        assertEquals(300, body.get("expiresIn"));

        verify(jwtService).generateToken(
                eq("admin"), anyCollection(), eq("POST"), eq("/ordenes/123")
        );
    }


    @Test
    void generarToken_DebeRechazarGETSinRoles() {

        request.setMethod("GET");
        request.setPath("/conductores/123");

        when(authentication.getAuthorities()).thenReturn(List.of());

        ResponseEntity<?> response =
                authController.generarToken(request, authentication);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

        verifyNoInteractions(jwtService);
    }
}
