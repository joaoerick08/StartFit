package br.edu.fitstart.controller;

import br.edu.fitstart.dto.AtualizarSerieRequest;
import br.edu.fitstart.dto.IniciarTreinoRequest;
import br.edu.fitstart.dto.SerieDto;
import br.edu.fitstart.dto.TreinoDto;
import br.edu.fitstart.dto.TreinoResumoDto;
import br.edu.fitstart.service.TreinoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/treinos")
public class TreinoController {

    private final TreinoService service;

    public TreinoController(TreinoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TreinoDto iniciar(@AuthenticationPrincipal Long usuarioId, @Valid @RequestBody IniciarTreinoRequest req) {
        return service.iniciar(usuarioId, req.rotinaId());
    }

    /** 200 com o treino aberto ou 204 se não houver nenhum. */
    @GetMapping("/em-andamento")
    public ResponseEntity<TreinoDto> emAndamento(@AuthenticationPrincipal Long usuarioId) {
        return service.emAndamento(usuarioId).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping
    public List<TreinoResumoDto> historico(@AuthenticationPrincipal Long usuarioId) {
        return service.historico(usuarioId);
    }

    @GetMapping("/{id}")
    public TreinoDto obter(@AuthenticationPrincipal Long usuarioId, @PathVariable Long id) {
        return service.obter(usuarioId, id);
    }

    @PutMapping("/series/{serieId}")
    public SerieDto atualizarSerie(@AuthenticationPrincipal Long usuarioId, @PathVariable Long serieId,
                                   @Valid @RequestBody AtualizarSerieRequest req) {
        return service.atualizarSerie(usuarioId, serieId, req);
    }

    @PostMapping("/{id}/finalizar")
    public TreinoDto finalizar(@AuthenticationPrincipal Long usuarioId, @PathVariable Long id) {
        return service.finalizar(usuarioId, id);
    }
}
