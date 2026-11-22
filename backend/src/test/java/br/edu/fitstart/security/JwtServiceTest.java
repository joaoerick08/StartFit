package br.edu.fitstart.security;

import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SEGREDO = "segredo-de-teste-com-mais-de-32-caracteres-ok";

    @Test
    void deveGerarTokenEExtrairOIdDoUsuario() {
        JwtService jwt = new JwtService(SEGREDO, 60_000);
        String token = jwt.gerar(42L, "ana@email.com");
        assertEquals(42L, jwt.extrairUsuarioId(token));
    }

    @Test
    void deveRejeitarTokenAdulterado() {
        JwtService jwt = new JwtService(SEGREDO, 60_000);
        String token = jwt.gerar(1L, "ana@email.com") + "x";
        assertThrows(JwtException.class, () -> jwt.extrairUsuarioId(token));
    }

    @Test
    void deveRejeitarTokenAssinadoComOutraChave() {
        String token = new JwtService("outra-chave-de-teste-com-mais-de-32-caracteres", 60_000).gerar(1L, "a@a.com");
        assertThrows(JwtException.class, () -> new JwtService(SEGREDO, 60_000).extrairUsuarioId(token));
    }

    @Test
    void deveRejeitarTokenExpirado() {
        JwtService jwt = new JwtService(SEGREDO, -1000);
        String token = jwt.gerar(1L, "ana@email.com");
        assertThrows(JwtException.class, () -> jwt.extrairUsuarioId(token));
    }
}
