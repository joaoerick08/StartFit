package br.edu.fitstart.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lê o cabeçalho "Authorization: Bearer ..." e, se o token for válido, autentica a requisição.
 * O "principal" é o id do usuário (Long). Não é um @Component: é criado na SecurityConfig
 * para não ser registrado duas vezes na cadeia de filtros.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecalho = request.getHeader("Authorization");
        if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
            try {
                Long usuarioId = jwtService.extrairUsuarioId(cabecalho.substring(7));
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(usuarioId, null, List.of()));
            } catch (JwtException e) {
                SecurityContextHolder.clearContext(); // token inválido: segue sem autenticação (401)
            }
        }
        chain.doFilter(request, response);
    }
}
