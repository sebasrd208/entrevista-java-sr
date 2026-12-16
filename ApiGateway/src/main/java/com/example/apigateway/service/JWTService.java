package com.example.apigateway.service;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import javax.crypto.SecretKey;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;

@Service
public class JWTService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    long expiration;

    SecretKey secretKey;

    @PostConstruct
    public void init() {
        byte[] keyBytes = io.jsonwebtoken.io.Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String username, Collection<? extends GrantedAuthority> authorities, String method, String path) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        List<String> roles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return Jwts.builder()
                .subject(username)
                .claim("authorities", roles)
                .claim("method", method.toUpperCase())
                .claim("path", path)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(secretKey)
                .compact();
    }

    // Extraer usuario
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Validar firma y expiración
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (io.jsonwebtoken.JwtException |
                 IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isAuthorizedForRequest(
            String token,
            String method,
            String path) {

        Claims claims = extractAllClaims(token);

        String tokenMethod = claims.get("method", String.class);
        String tokenPath = claims.get("path", String.class);

        return tokenMethod != null
                && tokenPath != null
                && tokenMethod.equalsIgnoreCase(method)
                && tokenPath.equals(path);
    }

    // Extraer roles
    public List<GrantedAuthority> extractAuthorities(String token) {

        Claims claims = extractAllClaims(token);

        List<?> roles = claims.get("authorities", List.class);

        return roles.stream()
                .map(Object::toString)
                .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                .map(GrantedAuthority.class::cast)
                .toList();
    }

    // Obtener información del JWT y verificar su firma
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
