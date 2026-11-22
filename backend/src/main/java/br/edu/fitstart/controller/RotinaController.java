package br.edu.fitstart.controller;

import br.edu.fitstart.dto.RotinaDto;
import br.edu.fitstart.dto.RotinaRequest;
import br.edu.fitstart.service.RotinaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rotinas")
public class RotinaController {

    private final RotinaService service;

    public RotinaController(RotinaService service) {
        this.service = service;
    }

    @GetMapping
    public List<RotinaDto> listar(@AuthenticationPrincipal Long usuarioId) {
        return service.listar(usuarioId);
    }

    @GetMapping("/{id}")
    public RotinaDto obter(@AuthenticationPrincipal Long usuarioId, @PathVariable Long id) {
        return service.obter(usuarioId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RotinaDto criar(@AuthenticationPrincipal Long usuarioId, @Valid @RequestBody RotinaRequest req) {
        return service.criar(usuarioId, req);
    }

    @PutMapping("/{id}")
    public RotinaDto atualizar(@AuthenticationPrincipal Long usuarioId, @PathVariable Long id,
                               @Valid @RequestBody RotinaRequest req) {
        return service.atualizar(usuarioId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Long usuarioId, @PathVariable Long id) {
        service.excluir(usuarioId, id);
    }
}
