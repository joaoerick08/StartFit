package br.edu.fitstart.dto;

import java.math.BigDecimal;

public record ItemRotinaDto(Long id, Long exercicioId, String exercicioNome, String grupoMuscular,
                            Integer ordem, Integer series, Integer repeticoes, BigDecimal cargaPlanejada) {
}
