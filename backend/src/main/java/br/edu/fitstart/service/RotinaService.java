package br.edu.fitstart.service;

import br.edu.fitstart.dto.ItemRotinaDto;
import br.edu.fitstart.dto.ItemRotinaRequest;
import br.edu.fitstart.dto.RotinaDto;
import br.edu.fitstart.dto.RotinaRequest;
import br.edu.fitstart.entity.Exercicio;
import br.edu.fitstart.entity.ItemRotina;
import br.edu.fitstart.entity.Rotina;
import br.edu.fitstart.exception.NegocioException;
import br.edu.fitstart.repository.ExercicioRepository;
import br.edu.fitstart.repository.RotinaRepository;
import br.edu.fitstart.repository.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Criação, edição e exclusão de rotinas de treino (RF04 e RF05). Toda consulta filtra pelo dono. */
@Service
public class RotinaService {

    private final RotinaRepository rotinaRepository;
    private final ExercicioRepository exercicioRepository;
    private final UsuarioRepository usuarioRepository;

    public RotinaService(RotinaRepository rotinaRepository, ExercicioRepository exercicioRepository,
                         UsuarioRepository usuarioRepository) {
        this.rotinaRepository = rotinaRepository;
        this.exercicioRepository = exercicioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<RotinaDto> listar(Long usuarioId) {
        return rotinaRepository.findByUsuarioIdOrderByNomeAsc(usuarioId).stream().map(this::paraDto).toList();
    }

    @Transactional(readOnly = true)
    public RotinaDto obter(Long usuarioId, Long id) {
        return paraDto(buscar(usuarioId, id));
    }

    @Transactional
    public RotinaDto criar(Long usuarioId, RotinaRequest req) {
        Rotina rotina = new Rotina();
        rotina.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        preencher(rotina, req);
        return paraDto(rotinaRepository.save(rotina));
    }

    @Transactional
    public RotinaDto atualizar(Long usuarioId, Long id, RotinaRequest req) {
        Rotina rotina = buscar(usuarioId, id);
        rotina.getItens().clear();
        preencher(rotina, req);
        return paraDto(rotinaRepository.save(rotina));
    }

    @Transactional
    public void excluir(Long usuarioId, Long id) {
        rotinaRepository.delete(buscar(usuarioId, id));
    }

    private Rotina buscar(Long usuarioId, Long id) {
        return rotinaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Rotina não encontrada."));
    }

    private void preencher(Rotina rotina, RotinaRequest req) {
        rotina.setNome(req.nome().trim());
        int ordem = 1;
        for (ItemRotinaRequest r : req.itens()) {
            Exercicio exercicio = exercicioRepository.findById(r.exercicioId())
                    .orElseThrow(() -> new NegocioException(HttpStatus.BAD_REQUEST, "Exercício inválido."));
            ItemRotina item = new ItemRotina();
            item.setExercicio(exercicio);
            item.setOrdem(ordem++);
            item.setSeries(r.series());
            item.setRepeticoes(r.repeticoes());
            item.setCargaPlanejada(r.cargaPlanejada());
            rotina.adicionarItem(item);
        }
    }

    private RotinaDto paraDto(Rotina rotina) {
        List<ItemRotinaDto> itens = rotina.getItens().stream()
                .map(i -> new ItemRotinaDto(i.getId(), i.getExercicio().getId(), i.getExercicio().getNome(),
                        i.getExercicio().getGrupoMuscular(), i.getOrdem(), i.getSeries(), i.getRepeticoes(),
                        i.getCargaPlanejada()))
                .toList();
        return new RotinaDto(rotina.getId(), rotina.getNome(), itens);
    }
}
