package br.edu.fitstart.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.edu.fitstart.dto.ItemRotinaRequest;
import br.edu.fitstart.dto.RotinaDto;
import br.edu.fitstart.dto.RotinaRequest;
import br.edu.fitstart.entity.Exercicio;
import br.edu.fitstart.entity.Rotina;
import br.edu.fitstart.entity.Usuario;
import br.edu.fitstart.exception.NegocioException;
import br.edu.fitstart.repository.ExercicioRepository;
import br.edu.fitstart.repository.RotinaRepository;
import br.edu.fitstart.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class RotinaServiceTest {

    private RotinaRepository rotinaRepo;
    private ExercicioRepository exercicioRepo;
    private UsuarioRepository usuarioRepo;
    private RotinaService service;

    @BeforeEach
    void preparar() {
        rotinaRepo = mock(RotinaRepository.class);
        exercicioRepo = mock(ExercicioRepository.class);
        usuarioRepo = mock(UsuarioRepository.class);
        service = new RotinaService(rotinaRepo, exercicioRepo, usuarioRepo);
        when(usuarioRepo.getReferenceById(1L)).thenReturn(new Usuario());
        when(rotinaRepo.save(any(Rotina.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void deveCriarRotinaNumerandoOsItensEmOrdem() {
        when(exercicioRepo.findById(10L)).thenReturn(Optional.of(exercicio(10L, "Agachamento livre")));
        when(exercicioRepo.findById(11L)).thenReturn(Optional.of(exercicio(11L, "Supino reto")));
        RotinaRequest req = new RotinaRequest(" Treino A ", List.of(
                new ItemRotinaRequest(10L, 3, 12, new BigDecimal("20")),
                new ItemRotinaRequest(11L, 3, 10, new BigDecimal("15.5"))));

        RotinaDto dto = service.criar(1L, req);

        assertEquals("Treino A", dto.nome());
        assertEquals(2, dto.itens().size());
        assertEquals(1, dto.itens().get(0).ordem());
        assertEquals(2, dto.itens().get(1).ordem());
        assertEquals("Supino reto", dto.itens().get(1).exercicioNome());
    }

    @Test
    void deveRecusarExercicioInexistente() {
        when(exercicioRepo.findById(99L)).thenReturn(Optional.empty());
        RotinaRequest req = new RotinaRequest("Treino A",
                List.of(new ItemRotinaRequest(99L, 3, 12, BigDecimal.ZERO)));

        NegocioException e = assertThrows(NegocioException.class, () -> service.criar(1L, req));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        verify(rotinaRepo, never()).save(any());
    }

    @Test
    void naoDeveEntregarRotinaDeOutroUsuario() {
        when(rotinaRepo.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.empty());

        NegocioException e = assertThrows(NegocioException.class, () -> service.obter(1L, 5L));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void atualizarDeveSubstituirTodosOsItens() {
        Rotina existente = new Rotina();
        existente.setId(5L);
        existente.setNome("Antiga");
        when(rotinaRepo.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.of(existente));
        when(exercicioRepo.findById(10L)).thenReturn(Optional.of(exercicio(10L, "Agachamento livre")));

        RotinaDto dto = service.atualizar(1L, 5L, new RotinaRequest("Nova",
                List.of(new ItemRotinaRequest(10L, 4, 8, new BigDecimal("30")))));

        assertEquals("Nova", dto.nome());
        assertEquals(1, dto.itens().size());
        assertEquals(4, dto.itens().get(0).series());
    }

    @Test
    void excluirDeveRemoverApenasRotinaDoProprioUsuario() {
        Rotina existente = new Rotina();
        when(rotinaRepo.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.of(existente));

        service.excluir(1L, 5L);

        verify(rotinaRepo).delete(existente);
    }

    private Exercicio exercicio(Long id, String nome) {
        Exercicio e = new Exercicio();
        e.setId(id);
        e.setNome(nome);
        e.setGrupoMuscular("Pernas");
        return e;
    }
}
