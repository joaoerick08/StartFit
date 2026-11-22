package br.edu.fitstart.controller;

import br.edu.fitstart.dto.ExercicioDto;
import br.edu.fitstart.service.ExercicioService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/exercicios")
public class ExercicioController {

    private final ExercicioService service;

    public ExercicioController(ExercicioService service) {
        this.service = service;
    }

    @GetMapping
    public List<ExercicioDto> listar(@RequestParam(required = false) String grupo) {
        return service.listar(grupo);
    }
}
