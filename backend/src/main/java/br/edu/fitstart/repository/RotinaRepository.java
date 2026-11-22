package br.edu.fitstart.repository;

import br.edu.fitstart.entity.Rotina;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RotinaRepository extends JpaRepository<Rotina, Long> {
    List<Rotina> findByUsuarioIdOrderByNomeAsc(Long usuarioId);
    Optional<Rotina> findByIdAndUsuarioId(Long id, Long usuarioId);
}
