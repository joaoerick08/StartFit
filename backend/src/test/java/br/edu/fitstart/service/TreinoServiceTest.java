package br.edu.fitstart.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import br.edu.fitstart.dto.AtualizarSerieRequest;
import br.edu.fitstart.dto.SerieDto;
import br.edu.fitstart.dto.TreinoDto;
import br.edu.fitstart.dto.TreinoResumoDto;
import br.edu.fitstart.entity.*;
import br.edu.fitstart.exception.NegocioException;
import br.edu.fitstart.repository.RotinaRepository;
import br.edu.fitstart.repository.SerieRegistradaRepository;
import br.edu.fitstart.repository.TreinoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

class TreinoServiceTest {

    private TreinoRepository treinoRepo;
    private RotinaRepository rotinaRepo;
    private SerieRegistradaRepository serieRepo;
    private TreinoService service;

    @BeforeEach
    void preparar() {
        treinoRepo = mock(TreinoRepository.class);
        rotinaRepo = mock(RotinaRepository.class);
        serieRepo = mock(SerieRegistradaRepository.class);
        service = new TreinoService(treinoRepo, rotinaRepo, serieRepo);
        when(treinoRepo.save(any(Treino.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void iniciarDeveCriarUmaSerieParaCadaSeriePlanejadaUsandoACargaPlanejada() {
        when(treinoRepo.findFirstByUsuarioIdAndFinalizadoEmIsNull(1L)).thenReturn(Optional.empty());
        when(rotinaRepo.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.of(rotina(3, 12, "20")));
        when(serieRepo.ultimasCargas(anyLong(), anyLong(), any(Pageable.class))).thenReturn(List.of());

        TreinoDto dto = service.iniciar(1L, 5L);

        assertEquals(3, dto.series().size());
        assertTrue(dto.series().stream().noneMatch(SerieDto::concluida));
        assertEquals(0, new BigDecimal("20").compareTo(dto.series().get(0).carga()));
        assertEquals(12, dto.series().get(0).repeticoes());
        assertEquals(List.of(1, 2, 3), dto.series().stream().map(SerieDto::numero).toList());
    }

    @Test
    void iniciarDeveSugerirAUltimaCargaUsadaNoExercicio() {
        when(treinoRepo.findFirstByUsuarioIdAndFinalizadoEmIsNull(1L)).thenReturn(Optional.empty());
        when(rotinaRepo.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.of(rotina(2, 10, "20")));
        when(serieRepo.ultimasCargas(anyLong(), anyLong(), any(Pageable.class)))
                .thenReturn(List.of(new BigDecimal("27.50")));

        TreinoDto dto = service.iniciar(1L, 5L);

        assertEquals(0, new BigDecimal("27.50").compareTo(dto.series().get(1).carga()));
    }

    @Test
    void iniciarDeveRecusarQuandoJaHaTreinoEmAndamento() {
        when(treinoRepo.findFirstByUsuarioIdAndFinalizadoEmIsNull(1L)).thenReturn(Optional.of(new Treino()));

        NegocioException e = assertThrows(NegocioException.class, () -> service.iniciar(1L, 5L));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(treinoRepo, never()).save(any());
    }

    @Test
    void iniciarDeveRecusarRotinaDeOutroUsuario() {
        when(treinoRepo.findFirstByUsuarioIdAndFinalizadoEmIsNull(1L)).thenReturn(Optional.empty());
        when(rotinaRepo.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.empty());

        NegocioException e = assertThrows(NegocioException.class, () -> service.iniciar(1L, 5L));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void atualizarSerieDeveGravarRepeticoesCargaEConclusao() {
        SerieRegistrada serie = serie(9L, treinoAberto());
        when(serieRepo.findByIdAndTreinoUsuarioId(9L, 1L)).thenReturn(Optional.of(serie));

        SerieDto dto = service.atualizarSerie(1L, 9L, new AtualizarSerieRequest(8, new BigDecimal("30"), true));

        assertEquals(8, dto.repeticoes());
        assertTrue(dto.concluida());
        assertEquals(0, new BigDecimal("30").compareTo(serie.getCarga()));
    }

    @Test
    void atualizarSerieDeveRecusarTreinoJaFinalizado() {
        Treino finalizado = treinoAberto();
        finalizado.setFinalizadoEm(LocalDateTime.now());
        when(serieRepo.findByIdAndTreinoUsuarioId(9L, 1L)).thenReturn(Optional.of(serie(9L, finalizado)));

        NegocioException e = assertThrows(NegocioException.class,
                () -> service.atualizarSerie(1L, 9L, new AtualizarSerieRequest(8, BigDecimal.TEN, true)));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void finalizarDeveExigirAoMenosUmaSerieConcluida() {
        Treino treino = treinoAberto();
        treino.adicionarSerie(serie(1L, treino));
        when(treinoRepo.findByIdAndUsuarioId(3L, 1L)).thenReturn(Optional.of(treino));

        NegocioException e = assertThrows(NegocioException.class, () -> service.finalizar(1L, 3L));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertNull(treino.getFinalizadoEm());
    }

    @Test
    void finalizarDeveRegistrarADataQuandoHaSerieConcluida() {
        Treino treino = treinoAberto();
        SerieRegistrada concluida = serie(1L, treino);
        concluida.setConcluida(true);
        treino.adicionarSerie(concluida);
        when(treinoRepo.findByIdAndUsuarioId(3L, 1L)).thenReturn(Optional.of(treino));

        TreinoDto dto = service.finalizar(1L, 3L);

        assertNotNull(dto.finalizadoEm());
    }

    @Test
    void finalizarDeveRecusarTreinoJaFinalizado() {
        Treino treino = treinoAberto();
        treino.setFinalizadoEm(LocalDateTime.now());
        when(treinoRepo.findByIdAndUsuarioId(3L, 1L)).thenReturn(Optional.of(treino));

        NegocioException e = assertThrows(NegocioException.class, () -> service.finalizar(1L, 3L));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void historicoDeveContarSeriesConcluidasEIndicarRotinaRemovida() {
        Treino treino = treinoAberto();
        treino.setRotina(null);
        treino.setFinalizadoEm(LocalDateTime.now());
        SerieRegistrada a = serie(1L, treino);
        a.setConcluida(true);
        treino.adicionarSerie(a);
        treino.adicionarSerie(serie(2L, treino));
        when(treinoRepo.findByUsuarioIdAndFinalizadoEmIsNotNullOrderByFinalizadoEmDesc(1L))
                .thenReturn(List.of(treino));

        List<TreinoResumoDto> historico = service.historico(1L);

        assertEquals(1, historico.size());
        assertEquals(1, historico.get(0).seriesConcluidas());
        assertEquals(2, historico.get(0).totalSeries());
        assertEquals("Rotina removida", historico.get(0).rotinaNome());
    }

    // ---- auxiliares
    private Exercicio exercicio() {
        Exercicio e = new Exercicio();
        e.setId(10L);
        e.setNome("Agachamento livre");
        e.setGrupoMuscular("Pernas");
        return e;
    }

    private Rotina rotina(int series, int repeticoes, String carga) {
        Rotina r = new Rotina();
        r.setId(5L);
        r.setNome("Treino A");
        r.setUsuario(new Usuario());
        ItemRotina item = new ItemRotina();
        item.setExercicio(exercicio());
        item.setOrdem(1);
        item.setSeries(series);
        item.setRepeticoes(repeticoes);
        item.setCargaPlanejada(new BigDecimal(carga));
        r.adicionarItem(item);
        return r;
    }

    private Treino treinoAberto() {
        Treino t = new Treino();
        t.setId(3L);
        t.setUsuario(new Usuario());
        return t;
    }

    private SerieRegistrada serie(Long id, Treino treino) {
        SerieRegistrada s = new SerieRegistrada();
        s.setId(id);
        s.setTreino(treino);
        s.setExercicio(exercicio());
        s.setNumero(1);
        s.setRepeticoes(10);
        s.setCarga(BigDecimal.TEN);
        return s;
    }
}
