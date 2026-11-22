package br.edu.fitstart.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.edu.fitstart.dto.AuthResponse;
import br.edu.fitstart.dto.LoginRequest;
import br.edu.fitstart.dto.RegistroRequest;
import br.edu.fitstart.entity.Usuario;
import br.edu.fitstart.exception.NegocioException;
import br.edu.fitstart.repository.UsuarioRepository;
import br.edu.fitstart.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    private UsuarioRepository repo;
    private PasswordEncoder encoder;
    private JwtService jwt;
    private AuthService service;

    @BeforeEach
    void preparar() {
        repo = mock(UsuarioRepository.class);
        encoder = new BCryptPasswordEncoder();
        jwt = new JwtService("segredo-de-teste-com-mais-de-32-caracteres-ok", 60_000);
        service = new AuthService(repo, encoder, jwt);
    }

    @Test
    void deveRegistrarUsuarioComSenhaCriptografadaEEmailNormalizado() {
        when(repo.existsByEmail("ana@email.com")).thenReturn(false);
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        AuthResponse resposta = service.registrar(new RegistroRequest(" Ana ", " ANA@Email.com ", "123456"));

        assertEquals("Ana", resposta.nome());
        assertEquals(7L, jwt.extrairUsuarioId(resposta.token()));
        verify(repo).save(argThat(u -> u.getEmail().equals("ana@email.com")
                && !u.getSenhaHash().equals("123456")
                && encoder.matches("123456", u.getSenhaHash())));
    }

    @Test
    void deveRecusarEmailJaCadastrado() {
        when(repo.existsByEmail("ana@email.com")).thenReturn(true);

        NegocioException e = assertThrows(NegocioException.class,
                () -> service.registrar(new RegistroRequest("Ana", "ana@email.com", "123456")));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(repo, never()).save(any());
    }

    @Test
    void deveEntrarComCredenciaisCorretas() {
        Usuario u = usuario(3L, "ana@email.com", "123456");
        when(repo.findByEmail("ana@email.com")).thenReturn(Optional.of(u));

        AuthResponse resposta = service.entrar(new LoginRequest("ana@email.com", "123456"));

        assertEquals(3L, jwt.extrairUsuarioId(resposta.token()));
    }

    @Test
    void deveRecusarSenhaIncorreta() {
        when(repo.findByEmail("ana@email.com")).thenReturn(Optional.of(usuario(3L, "ana@email.com", "123456")));

        NegocioException e = assertThrows(NegocioException.class,
                () -> service.entrar(new LoginRequest("ana@email.com", "errada")));

        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatus());
    }

    @Test
    void deveRecusarEmailInexistenteComMesmaMensagemDaSenhaErrada() {
        when(repo.findByEmail("x@x.com")).thenReturn(Optional.empty());

        NegocioException e = assertThrows(NegocioException.class,
                () -> service.entrar(new LoginRequest("x@x.com", "123456")));

        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatus());
        assertEquals("E-mail ou senha inválidos.", e.getMessage());
    }

    private Usuario usuario(Long id, String email, String senha) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome("Ana");
        u.setEmail(email);
        u.setSenhaHash(encoder.encode(senha));
        return u;
    }
}
