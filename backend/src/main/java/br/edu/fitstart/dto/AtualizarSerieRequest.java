package br.edu.fitstart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AtualizarSerieRequest(
        @NotNull @Min(1) Integer repeticoes,
        @NotNull @DecimalMin("0") @Digits(integer = 4, fraction = 2) BigDecimal carga,
        @NotNull Boolean concluida) {
}
