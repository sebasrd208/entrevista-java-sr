package com.example.apigateway.config;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import com.example.apigateway.service.JWTService;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JWTService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        // Si no existe Bearer Token, continúa.
        // Spring Security decidirá si la ruta permite acceso anónimo.
        if (authorization == null ||
                !authorization.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);

        try {

            // 1. Validar firma y expiración
            if (!jwtService.isTokenValid(token)) {
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Token inválido o expirado"
                );
                return;
            }

            // 2. Obtener usuario
            String username = jwtService.extractUsername(token);

            // 3. Validar método HTTP y ruta
            if (!jwtService.isAuthorizedForRequest(
                    token,
                    request.getMethod(),
                    request.getServletPath())) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "El token no tiene permisos para este endpoint"
                );
                return;
            }

            // 4. Obtener roles
            var authorities = jwtService.extractAuthorities(token);

            // 5. Crear autenticación
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            authorities
                    );

            // 6. Registrar autenticación
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (Exception e) {

            SecurityContextHolder.clearContext();

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "No fue posible validar el token"
            );
            return;
        }

        // Continuar con Spring Security y Gateway
        filterChain.doFilter(request, response);
    }
}
