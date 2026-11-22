package br.edu.fitstart.dto;

import java.time.LocalDateTime;

public record TreinoResumoDto(Long id, String rotinaNome, LocalDateTime iniciadoEm,
                              LocalDateTime finalizadoEm, long seriesConcluidas, long totalSeries) {
}
