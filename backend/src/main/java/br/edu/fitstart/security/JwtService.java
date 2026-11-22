package br.edu.fitstart.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Gera e valida tokens JWT (assinatura HMAC). O assunto do token é o id do usuário. */
@Service
public class JwtService {

    private final SecretKey chave;
    private final long validadeMs;

    public JwtService(@Value("${app.jwt-secret}") String segredo,
                      @Value("${app.jwt-expiration-ms:86400000}") long validadeMs) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.validadeMs = validadeMs;
    }

    public String gerar(Long usuarioId, String email) {
        Date agora = new Date();
        return Jwts.builder()
                .subject(String.valueOf(usuarioId))
                .claim("email", email)
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + validadeMs))
                .signWith(chave)
                .compact();
    }

    /** Devolve o id do usuário; lança JwtException se o token for inválido, adulterado ou expirado. */
    public Long extrairUsuarioId(String token) {
        try {
            String subject = Jwts.parser().verifyWith(chave).build()
                    .parseSignedClaims(token).getPayload().getSubject();
            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new JwtException("Token com assunto inválido", e);
        }
    }
}
