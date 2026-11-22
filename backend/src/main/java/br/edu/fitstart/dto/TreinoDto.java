package br.edu.fitstart.dto;

import java.time.LocalDateTime;
import java.util.List;

public record TreinoDto(Long id, Long rotinaId, String rotinaNome, LocalDateTime iniciadoEm,
                        LocalDateTime finalizadoEm, List<SerieDto> series) {
}
