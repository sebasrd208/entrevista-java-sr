package com.example.apigateway.config;

import java.util.List;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.Test;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.example.apigateway.service.JWTService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@ExtendWith(MockitoExtension.class)
public class JWTAuthenticationFilterTest {

    @Mock
    JWTService jwtService;

    @Mock
    HttpServletRequest request;

    @Mock
    HttpServletResponse response;

    @Mock
    FilterChain filterChain;

    @InjectMocks
    JWTAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_SinAuthorization_DebeContinuarCadena() throws Exception {

        when(request.getHeader("Authorization")).thenReturn(null);

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    @Test
    void doFilter_SinBearer_DebeContinuarCadena() throws Exception {

        when(request.getHeader("Authorization"))
                .thenReturn("Basic token123");

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    @Test
    void doFilter_TokenInvalido_DebeRetornar401() throws Exception {

        String token = "token-invalido";

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.isTokenValid(token)).thenReturn(false);

        filter.doFilter(request, response, filterChain);

        verify(response).sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Token inválido o expirado"
        );

        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void doFilter_TokenSinPermisos_DebeRetornar403() throws Exception {

        String token = "token-sin-permisos";

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.isTokenValid(token)).thenReturn(true);
        when(jwtService.extractUsername(token)).thenReturn("usuario");

        when(request.getMethod()).thenReturn("POST");
        when(request.getServletPath()).thenReturn("/usuarios/admin");

        when(jwtService.isAuthorizedForRequest(
                token, "POST", "/usuarios/admin"
        )).thenReturn(false);

        filter.doFilter(request, response, filterChain);

        verify(response).sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "El token no tiene permisos para este endpoint"
        );

        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void doFilter_TokenValidoYAutorizado_DebeAutenticarUsuario()
            throws Exception {

        String token = "token-valido";

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(request.getMethod()).thenReturn("GET");
        when(request.getServletPath()).thenReturn("/usuarios");

        when(jwtService.isTokenValid(token)).thenReturn(true);
        when(jwtService.extractUsername(token)).thenReturn("usuario");

        when(jwtService.isAuthorizedForRequest(
                token, "GET", "/usuarios"
        )).thenReturn(true);

        when(jwtService.extractAuthorities(token))
                .thenReturn(List.of(
                        new SimpleGrantedAuthority("ROLE_ADMIN")
                ));

        filter.doFilter(request, response, filterChain);

        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals("usuario", authentication.getPrincipal());
        assertTrue(authentication.isAuthenticated());
        assertEquals(
                "ROLE_ADMIN",
                authentication.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_ExcepcionAlValidarToken_DebeRetornar401()
            throws Exception {

        String token = "token-error";

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.isTokenValid(token))
                .thenThrow(new RuntimeException("Error de validación"));

        filter.doFilter(request, response, filterChain);

        verify(response).sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "No fue posible validar el token"
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain, never()).doFilter(request, response);
    }
}
