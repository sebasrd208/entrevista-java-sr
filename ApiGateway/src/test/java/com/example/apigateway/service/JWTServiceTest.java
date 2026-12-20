package com.example.apigateway.service;

import java.util.Date;
import java.util.List;
import io.jsonwebtoken.Jwts;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.core.GrantedAuthority;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@ExtendWith(MockitoExtension.class)
public class JWTServiceTest {

    private JWTService jwtService;

    private SecretKey secretKey;

    @BeforeEach
    void setUp() {

        jwtService = new JWTService();

        secretKey = Jwts.SIG.HS256.key().build();

        ReflectionTestUtils.setField(
                jwtService, "secretKey", secretKey);

        ReflectionTestUtils.setField(
                jwtService, "expiration", 300000L);
    }

    @Test
    void generateToken_DebeGenerarTokenCorrectamente() {

        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );

        String token = jwtService.generateToken(
                "sebas",
                authorities,
                "GET",
                "/ordenes"
        );

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("sebas", jwtService.extractUsername(token));
    }

    @Test
    void extractUsername_DebeRetornarNombreUsuario() {

        String token = jwtService.generateToken(
                "sebas",
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                "GET",
                "/ordenes"
        );

        String username = jwtService.extractUsername(token);

        assertEquals("sebas", username);
    }

    @Test
    void isTokenValid_DebeRetornarTrueConTokenValido() {

        String token = jwtService.generateToken(
                "sebas",
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                "GET",
                "/ordenes"
        );

        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void isTokenValid_DebeRetornarFalseConTokenInvalido() {

        String token = "token.invalido";

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void isAuthorizedForRequest_DebeAutorizarMetodoYRutaCorrectos() {

        String token = jwtService.generateToken(
                "sebas",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")),
                "GET",
                "/ordenes"
        );

        assertTrue(jwtService.isAuthorizedForRequest(
                token, "GET", "/ordenes"));
    }

    @Test
    void isAuthorizedForRequest_DebeRechazarMetodoIncorrecto() {

        String token = jwtService.generateToken(
                "sebas",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")),
                "GET",
                "/ordenes"
        );

        assertFalse(jwtService.isAuthorizedForRequest(
                token, "POST", "/ordenes"));
    }

    @Test
    void isAuthorizedForRequest_DebeRechazarRutaIncorrecta() {

        String token = jwtService.generateToken(
                "sebas",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")),
                "GET",
                "/ordenes"
        );

        assertFalse(jwtService.isAuthorizedForRequest(
                token, "GET", "/conductores"));
    }

    @Test
    void isAuthorizedForRequest_DebeRechazarTokenSinMetodo() {

        String token = Jwts.builder()
                .subject("sebas")
                .claim("path", "/ordenes")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 300000))
                .signWith(secretKey)
                .compact();

        assertFalse(jwtService.isAuthorizedForRequest(
                token, "GET", "/ordenes"
        ));
    }

    @Test
    void isAuthorizedForRequest_DebeRechazarTokenSinRuta() {

        String token = Jwts.builder()
                .subject("sebas")
                .claim("method", "GET")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 300000))
                .signWith(secretKey)
                .compact();

        assertFalse(jwtService.isAuthorizedForRequest(
                token, "GET", "/ordenes"
        ));
    }

    @Test
    void isAuthorizedForRequest_DebeAceptarMetodoSinImportarMayusculas() {

        String token = jwtService.generateToken(
                "sebas",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")),
                "GET",
                "/ordenes"
        );

        assertTrue(jwtService.isAuthorizedForRequest(
                token, "get", "/ordenes"
        ));
    }

    @Test
    void extractAuthorities_DebeRetornarLosRolesDelToken() {

        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN"),
                new SimpleGrantedAuthority("ROLE_USER")
        );

        String token = jwtService.generateToken(
                "sebas",
                authorities,
                "GET",
                "/ordenes"
        );

        List<GrantedAuthority> extracted =
                jwtService.extractAuthorities(token);

        assertEquals(2, extracted.size());
        assertTrue(extracted.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(extracted.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void isTokenValid_DebeRechazarTokenExpirado() {

        Date now = new Date();
        Date issuedAt = new Date(now.getTime() - 120000);
        Date expiration = new Date(now.getTime() - 60000);

        String expiredToken = Jwts.builder()
                .subject("sebas")
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(secretKey)
                .compact();

        assertFalse(jwtService.isTokenValid(expiredToken));
    }
}

