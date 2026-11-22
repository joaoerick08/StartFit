package br.edu.fitstart.dto;

import java.math.BigDecimal;

public record SerieDto(Long id, Long exercicioId, String exercicioNome, Integer numero,
                       Integer repeticoes, BigDecimal carga, boolean concluida) {
}
