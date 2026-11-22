package br.edu.fitstart.controller;

import br.edu.fitstart.dto.AuthResponse;
import br.edu.fitstart.dto.LoginRequest;
import br.edu.fitstart.dto.RegistroRequest;
import br.edu.fitstart.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest req) {
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public AuthResponse entrar(@Valid @RequestBody LoginRequest req) {
        return authService.entrar(req);
    }
}
