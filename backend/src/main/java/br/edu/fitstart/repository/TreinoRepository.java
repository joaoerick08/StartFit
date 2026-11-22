package br.edu.fitstart.repository;

import br.edu.fitstart.entity.Treino;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TreinoRepository extends JpaRepository<Treino, Long> {
    Optional<Treino> findFirstByUsuarioIdAndFinalizadoEmIsNull(Long usuarioId);
    Optional<Treino> findByIdAndUsuarioId(Long id, Long usuarioId);
    List<Treino> findByUsuarioIdAndFinalizadoEmIsNotNullOrderByFinalizadoEmDesc(Long usuarioId);
}
