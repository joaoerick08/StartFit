package br.edu.fitstart.dto;

import java.util.List;

public record RotinaDto(Long id, String nome, List<ItemRotinaDto> itens) {
}
