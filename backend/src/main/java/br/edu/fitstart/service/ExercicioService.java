package br.edu.fitstart.service;

import br.edu.fitstart.dto.ExercicioDto;
import br.edu.fitstart.entity.Exercicio;
import br.edu.fitstart.repository.ExercicioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Biblioteca de exercícios (RF03). */
@Service
public class ExercicioService {

    private final ExercicioRepository repository;

    public ExercicioService(ExercicioRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ExercicioDto> listar(String grupoMuscular) {
        List<Exercicio> exercicios = (grupoMuscular == null || grupoMuscular.isBlank())
                ? repository.findAllByOrderByGrupoMuscularAscNomeAsc()
                : repository.findByGrupoMuscularIgnoreCaseOrderByNomeAsc(grupoMuscular.trim());
        return exercicios.stream()
                .map(e -> new ExercicioDto(e.getId(), e.getNome(), e.getGrupoMuscular(), e.getDescricao()))
                .toList();
    }
}
