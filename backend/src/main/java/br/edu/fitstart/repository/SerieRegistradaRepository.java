package br.edu.fitstart.repository;

import br.edu.fitstart.entity.SerieRegistrada;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SerieRegistradaRepository extends JpaRepository<SerieRegistrada, Long> {

    Optional<SerieRegistrada> findByIdAndTreinoUsuarioId(Long id, Long usuarioId);

    /** Cargas das séries concluídas mais recentes do exercício (a primeira é a última usada). */
    @Query("""
           select s.carga from SerieRegistrada s
           where s.treino.usuario.id = :usuarioId
             and s.exercicio.id = :exercicioId
             and s.concluida = true
             and s.treino.finalizadoEm is not null
           order by s.treino.finalizadoEm desc, s.numero desc
           """)
    List<BigDecimal> ultimasCargas(@Param("usuarioId") Long usuarioId,
                                   @Param("exercicioId") Long exercicioId,
                                   Pageable pageable);
}
