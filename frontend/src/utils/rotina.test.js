import { describe, expect, it } from "vitest";
import { novoItem, paraRequisicao, validarRotina } from "./rotina.js";

const item = (extra = {}) => ({ ...novoItem(1), ...extra });

describe("validarRotina", () => {
  it("aceita rotina completa", () => {
    expect(validarRotina({ nome: "Treino A", itens: [item()] })).toBeNull();
  });
  it("exige nome", () => {
    expect(validarRotina({ nome: "  ", itens: [item()] })).toMatch(/nome/i);
  });
  it("exige ao menos um exercício", () => {
    expect(validarRotina({ nome: "A", itens: [] })).toMatch(/ao menos um/i);
  });
  it("exige exercício escolhido em cada linha", () => {
    expect(validarRotina({ nome: "A", itens: [item({ exercicioId: "" })] })).toMatch(/exercício/i);
  });
  it("recusa séries, repetições e carga inválidas", () => {
    expect(validarRotina({ nome: "A", itens: [item({ series: 0 })] })).toMatch(/séries/i);
    expect(validarRotina({ nome: "A", itens: [item({ repeticoes: 0 })] })).toMatch(/repetições/i);
    expect(validarRotina({ nome: "A", itens: [item({ cargaPlanejada: -1 })] })).toMatch(/carga/i);
  });
});

describe("paraRequisicao", () => {
  it("converte textos do formulário em números e remove espaços do nome", () => {
    const corpo = paraRequisicao({
      nome: " Treino A ",
      itens: [{ exercicioId: "3", series: "4", repeticoes: "8", cargaPlanejada: "12.5" }],
    });
    expect(corpo).toEqual({
      nome: "Treino A",
      itens: [{ exercicioId: 3, series: 4, repeticoes: 8, cargaPlanejada: 12.5 }],
    });
  });
});
