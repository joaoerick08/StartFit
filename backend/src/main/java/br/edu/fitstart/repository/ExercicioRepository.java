package br.edu.fitstart.repository;

import br.edu.fitstart.entity.Exercicio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExercicioRepository extends JpaRepository<Exercicio, Long> {
    List<Exercicio> findAllByOrderByGrupoMuscularAscNomeAsc();
    List<Exercicio> findByGrupoMuscularIgnoreCaseOrderByNomeAsc(String grupoMuscular);
}
