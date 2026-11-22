package br.edu.fitstart.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RotinaRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotEmpty @Valid List<ItemRotinaRequest> itens) {
}
