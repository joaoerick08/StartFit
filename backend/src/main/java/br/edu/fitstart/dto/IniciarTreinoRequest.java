package br.edu.fitstart.dto;

import jakarta.validation.constraints.NotNull;

public record IniciarTreinoRequest(@NotNull Long rotinaId) {
}
