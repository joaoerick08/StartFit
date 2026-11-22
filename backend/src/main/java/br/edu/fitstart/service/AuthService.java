package br.edu.fitstart.service;

import br.edu.fitstart.dto.AuthResponse;
import br.edu.fitstart.dto.LoginRequest;
import br.edu.fitstart.dto.RegistroRequest;
import br.edu.fitstart.entity.Usuario;
import br.edu.fitstart.exception.NegocioException;
import br.edu.fitstart.repository.UsuarioRepository;
import br.edu.fitstart.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cadastro e login de usuários (RF01). */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String email = normalizar(req.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw new NegocioException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(req.nome().trim());
        usuario.setEmail(email);
        usuario.setSenhaHash(passwordEncoder.encode(req.senha()));
        usuario = usuarioRepository.save(usuario);
        return new AuthResponse(jwtService.gerar(usuario.getId(), usuario.getEmail()), usuario.getNome());
    }

    @Transactional(readOnly = true)
    public AuthResponse entrar(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByEmail(normalizar(req.email()))
                .filter(u -> passwordEncoder.matches(req.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos."));
        return new AuthResponse(jwtService.gerar(usuario.getId(), usuario.getEmail()), usuario.getNome());
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
