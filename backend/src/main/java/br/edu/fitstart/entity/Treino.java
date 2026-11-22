package br.edu.fitstart.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "treino")
public class Treino {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /** Pode ser nulo: se a rotina for excluída, o histórico do treino é mantido. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rotina_id")
    private Rotina rotina;

    @Column(name = "iniciado_em", nullable = false)
    private LocalDateTime iniciadoEm = LocalDateTime.now();

    @Column(name = "finalizado_em")
    private LocalDateTime finalizadoEm;

    @OneToMany(mappedBy = "treino", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<SerieRegistrada> series = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Rotina getRotina() { return rotina; }
    public void setRotina(Rotina rotina) { this.rotina = rotina; }
    public LocalDateTime getIniciadoEm() { return iniciadoEm; }
    public void setIniciadoEm(LocalDateTime iniciadoEm) { this.iniciadoEm = iniciadoEm; }
    public LocalDateTime getFinalizadoEm() { return finalizadoEm; }
    public void setFinalizadoEm(LocalDateTime finalizadoEm) { this.finalizadoEm = finalizadoEm; }
    public List<SerieRegistrada> getSeries() { return series; }

    public boolean isFinalizado() {
        return finalizadoEm != null;
    }

    public void adicionarSerie(SerieRegistrada serie) {
        serie.setTreino(this);
        series.add(serie);
    }
}
