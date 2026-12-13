package com.verdehubskills.api.security;

import com.verdehubskills.api.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Emissão e leitura do token JWT (HS256). O papel vem SEMPRE do token assinado,
 * nunca de um campo enviado pelo cliente na requisição.
 */
@Service
public class TokenService {

    private final SecretKey chave;
    private final long expiracaoMinutos;

    public TokenService(
            @Value("${verdehub.jwt.secret:}") String segredo,
            @Value("${verdehub.jwt.expiracao-minutos:120}") long expiracaoMinutos
    ) {
        if (segredo == null || segredo.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "Defina JWT_SECRET com pelo menos 32 caracteres (variável de ambiente JWT_SECRET).");
        }
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMinutos = expiracaoMinutos;
    }

    public String gerar(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("papel", usuario.getPapel())
                .claim("talentoId", usuario.getTalentoId())
                .claim("recrutadorId", usuario.getRecrutadorId())
                .claim("trocarSenha", Boolean.TRUE.equals(usuario.getTrocarSenha()))
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plusSeconds(expiracaoMinutos * 60)))
                .signWith(chave)
                .compact();
    }

    /** Devolve as claims do token, ou null se inválido/expirado. */
    public Claims ler(String token) {
        try {
            return Jwts.parser().verifyWith(chave).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public long getExpiracaoMinutos() { return expiracaoMinutos; }
}
