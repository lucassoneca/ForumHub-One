package com.example.forumhub.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.forumhub.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class TokenService {

    private static final String EMISSOR = "API-ForumHub";

    private final Algorithm algoritmo;
    private final Duration expiration;

    public TokenService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") Duration expiration) {
        String chave = secret.isBlank() ? UUID.randomUUID() + "" + UUID.randomUUID() : secret;
        if (chave.length() < 32) {
            throw new IllegalStateException("JWT_SECRET precisa ter pelo menos 32 caracteres.");
        }
        this.algoritmo = Algorithm.HMAC256(chave);
        this.expiration = expiration;
    }

    /** Gera um token JWT para o usuário autenticado */
    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return JWT.create()
                .withIssuer(EMISSOR)
                .withSubject(usuario.getUsername())
                .withIssuedAt(agora)
                .withExpiresAt(agora.plus(expiration))
                .sign(algoritmo);
    }

    /** Valida o token e retorna o username (subject). Vazio se o token for inválido ou estiver vencido. */
    public Optional<String> getSubject(String token) {
        try {
            return Optional.of(JWT.require(algoritmo).withIssuer(EMISSOR).build().verify(token).getSubject());
        } catch (JWTVerificationException e) {
            return Optional.empty();
        }
    }
}
