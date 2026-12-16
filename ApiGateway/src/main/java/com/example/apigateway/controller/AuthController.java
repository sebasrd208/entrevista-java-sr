package com.example.apigateway.controller;

import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.example.apigateway.service.JWTService;
import com.example.apigateway.entity.JWTRequestDTO;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    JWTService jwtService;

    @PostMapping("/token")
    public ResponseEntity<?> generarToken(
            @Valid @RequestBody JWTRequestDTO request,
            Authentication authentication) {

        String method = request.getMethod().toUpperCase();
        String path = request.getPath();

        if (!rutaPermitida(method, path)) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "mensaje", "La ruta o el método no están permitidos"
                    ));
        }

        boolean esAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean esUsuario = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        if (method.equals("GET") && !esUsuario && !esAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "mensaje", "No tienes permisos para consultar este recurso"
                    ));
        }

        if (!method.equals("GET") && !esAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "mensaje", "Se requiere el rol ADMIN para esta operación"
                    ));
        }

        String token = jwtService.generateToken(
                authentication.getName(),
                authentication.getAuthorities(),
                method,
                path
        );

        return ResponseEntity.ok(Map.of(
                "token", token,
                "tokenType", "Bearer",
                "expiresIn", 300
        ));
    }

    private boolean rutaPermitida(String method, String path) {

        if (path == null) {
            return false;
        }

        boolean rutaValida = path.matches(
                "^/(conductores|ordenes|asignaciones)/.+"
        );

        return rutaValida &&
                switch (method) {
                    case "GET", "POST", "PUT", "DELETE", "PATCH" -> true;
                    default -> false;
                };
    }
}
