package br.edu.fitstart.service;

import br.edu.fitstart.dto.AtualizarSerieRequest;
import br.edu.fitstart.dto.SerieDto;
import br.edu.fitstart.dto.TreinoDto;
import br.edu.fitstart.dto.TreinoResumoDto;
import br.edu.fitstart.entity.ItemRotina;
import br.edu.fitstart.entity.Rotina;
import br.edu.fitstart.entity.SerieRegistrada;
import br.edu.fitstart.entity.Treino;
import br.edu.fitstart.exception.NegocioException;
import br.edu.fitstart.repository.RotinaRepository;
import br.edu.fitstart.repository.SerieRegistradaRepository;
import br.edu.fitstart.repository.TreinoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registro de treinos (RF06 e RF07) e histórico (RF08). */
@Service
public class TreinoService {

    private final TreinoRepository treinoRepository;
    private final RotinaRepository rotinaRepository;
    private final SerieRegistradaRepository serieRepository;

    public TreinoService(TreinoRepository treinoRepository, RotinaRepository rotinaRepository,
                         SerieRegistradaRepository serieRepository) {
        this.treinoRepository = treinoRepository;
        this.rotinaRepository = rotinaRepository;
        this.serieRepository = serieRepository;
    }

    /**
     * Inicia um treino a partir de uma rotina, criando uma série pendente para cada série planejada.
     * A carga inicial é a última carga concluída no exercício; se não houver, a carga planejada.
     */
    @Transactional
    public TreinoDto iniciar(Long usuarioId, Long rotinaId) {
        if (treinoRepository.findFirstByUsuarioIdAndFinalizadoEmIsNull(usuarioId).isPresent()) {
            throw new NegocioException(HttpStatus.CONFLICT,
                    "Já existe um treino em andamento. Finalize-o antes de iniciar outro.");
        }
        Rotina rotina = rotinaRepository.findByIdAndUsuarioId(rotinaId, usuarioId)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Rotina não encontrada."));

        Treino treino = new Treino();
        treino.setUsuario(rotina.getUsuario());
        treino.setRotina(rotina);
        treino.setIniciadoEm(LocalDateTime.now());

        for (ItemRotina item : rotina.getItens()) {
            BigDecimal carga = serieRepository
                    .ultimasCargas(usuarioId, item.getExercicio().getId(), PageRequest.of(0, 1))
                    .stream().findFirst().orElse(item.getCargaPlanejada());
            for (int numero = 1; numero <= item.getSeries(); numero++) {
                SerieRegistrada serie = new SerieRegistrada();
                serie.setExercicio(item.getExercicio());
                serie.setNumero(numero);
                serie.setRepeticoes(item.getRepeticoes());
                serie.setCarga(carga);
                serie.setConcluida(false);
                treino.adicionarSerie(serie);
            }
        }
        return paraDto(treinoRepository.save(treino));
    }

    @Transactional(readOnly = true)
    public Optional<TreinoDto> emAndamento(Long usuarioId) {
        return treinoRepository.findFirstByUsuarioIdAndFinalizadoEmIsNull(usuarioId).map(this::paraDto);
    }

    @Transactional(readOnly = true)
    public TreinoDto obter(Long usuarioId, Long id) {
        return paraDto(buscar(usuarioId, id));
    }

    @Transactional
    public SerieDto atualizarSerie(Long usuarioId, Long serieId, AtualizarSerieRequest req) {
        SerieRegistrada serie = serieRepository.findByIdAndTreinoUsuarioId(serieId, usuarioId)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Série não encontrada."));
        if (serie.getTreino().isFinalizado()) {
            throw new NegocioException(HttpStatus.CONFLICT, "O treino já foi finalizado e não pode ser alterado.");
        }
        serie.setRepeticoes(req.repeticoes());
        serie.setCarga(req.carga());
        serie.setConcluida(req.concluida());
        return paraSerieDto(serie);
    }

    @Transactional
    public TreinoDto finalizar(Long usuarioId, Long id) {
        Treino treino = buscar(usuarioId, id);
        if (treino.isFinalizado()) {
            throw new NegocioException(HttpStatus.CONFLICT, "O treino já foi finalizado.");
        }
        if (treino.getSeries().stream().noneMatch(SerieRegistrada::isConcluida)) {
            throw new NegocioException(HttpStatus.BAD_REQUEST,
                    "Conclua ao menos uma série antes de finalizar o treino.");
        }
        treino.setFinalizadoEm(LocalDateTime.now());
        return paraDto(treino);
    }

    @Transactional(readOnly = true)
    public List<TreinoResumoDto> historico(Long usuarioId) {
        return treinoRepository.findByUsuarioIdAndFinalizadoEmIsNotNullOrderByFinalizadoEmDesc(usuarioId)
                .stream()
                .map(t -> new TreinoResumoDto(t.getId(), nomeDaRotina(t), t.getIniciadoEm(), t.getFinalizadoEm(),
                        t.getSeries().stream().filter(SerieRegistrada::isConcluida).count(),
                        t.getSeries().size()))
                .toList();
    }

    private Treino buscar(Long usuarioId, Long id) {
        return treinoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Treino não encontrado."));
    }

    private String nomeDaRotina(Treino treino) {
        return treino.getRotina() != null ? treino.getRotina().getNome() : "Rotina removida";
    }

    private TreinoDto paraDto(Treino t) {
        return new TreinoDto(t.getId(), t.getRotina() != null ? t.getRotina().getId() : null, nomeDaRotina(t),
                t.getIniciadoEm(), t.getFinalizadoEm(), t.getSeries().stream().map(this::paraSerieDto).toList());
    }

    private SerieDto paraSerieDto(SerieRegistrada s) {
        return new SerieDto(s.getId(), s.getExercicio().getId(), s.getExercicio().getNome(), s.getNumero(),
                s.getRepeticoes(), s.getCarga(), s.isConcluida());
    }
}
