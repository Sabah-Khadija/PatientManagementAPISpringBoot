package com.patientmanagment.authservice.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey secretKey;

    public JwtUtil(@Value("${jwt.secret:defaultSecretKeyForDevelopment123456789012}") String secret) {
        // Solution SIMPLE : utiliser directement la chaîne sans Base64
        // Assurez-vous que la clé a au moins 32 caractères
        String safeSecret = ensureKeyLength(secret, 32);
        this.secretKey = Keys.hmacShaKeyFor(safeSecret.getBytes(StandardCharsets.UTF_8));
    }

    private String ensureKeyLength(String key, int minLength) {
        if (key.length() >= minLength) {
            return key;
        }
        // Étendre la clé si elle est trop courte
        StringBuilder extendedKey = new StringBuilder(key);
        while (extendedKey.length() < minLength) {
            extendedKey.append("0"); // ou tout autre caractère de remplissage
        }
        return extendedKey.toString();
    }

    public String generateToken(String email, String role) {
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10 hours
                .signWith(secretKey)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (SignatureException e) {
            System.err.println("Invalid JWT signature: " + e.getMessage());
            return false;
        } catch (ExpiredJwtException e) {
            System.err.println("JWT token is expired: " + e.getMessage());
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            System.err.println("Invalid JWT token: " + e.getMessage());
            return false;
        }
    }


    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}