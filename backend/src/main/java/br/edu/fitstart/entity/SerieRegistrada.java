package br.edu.fitstart.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "serie_registrada")
public class SerieRegistrada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "treino_id", nullable = false)
    private Treino treino;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercicio_id", nullable = false)
    private Exercicio exercicio;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false)
    private Integer repeticoes;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal carga = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean concluida;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Treino getTreino() { return treino; }
    public void setTreino(Treino treino) { this.treino = treino; }
    public Exercicio getExercicio() { return exercicio; }
    public void setExercicio(Exercicio exercicio) { this.exercicio = exercicio; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }
    public Integer getRepeticoes() { return repeticoes; }
    public void setRepeticoes(Integer repeticoes) { this.repeticoes = repeticoes; }
    public BigDecimal getCarga() { return carga; }
    public void setCarga(BigDecimal carga) { this.carga = carga; }
    public boolean isConcluida() { return concluida; }
    public void setConcluida(boolean concluida) { this.concluida = concluida; }
}
