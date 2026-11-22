import { describe, expect, it } from "vitest";
import { agruparSeries, contarConcluidas, formatarData, formatarDuracao } from "./treino.js";

const serie = (id, exercicioId, nome, concluida = false) => ({ id, exercicioId, exercicioNome: nome, concluida });

describe("agruparSeries", () => {
  it("agrupa por exercício mantendo a ordem original", () => {
    const grupos = agruparSeries([serie(1, 10, "Agachamento"), serie(2, 10, "Agachamento"), serie(3, 11, "Supino")]);
    expect(grupos.map((g) => [g.nome, g.series.length])).toEqual([["Agachamento", 2], ["Supino", 1]]);
  });
  it("devolve lista vazia sem séries", () => {
    expect(agruparSeries([])).toEqual([]);
  });
});

describe("contarConcluidas", () => {
  it("conta apenas as séries concluídas", () => {
    expect(contarConcluidas([serie(1, 1, "A", true), serie(2, 1, "A"), serie(3, 1, "A", true)])).toBe(2);
  });
});

describe("formatarData", () => {
  it("formata data e hora", () => {
    expect(formatarData("2026-11-21T14:30:15")).toBe("21/11/2026 14:30");
  });
  it("trata valor vazio", () => {
    expect(formatarData(null)).toBe("");
  });
});

describe("formatarDuracao", () => {
  it("mostra minutos abaixo de uma hora", () => {
    expect(formatarDuracao("2026-11-21T10:00:00", "2026-11-21T10:45:00")).toBe("45 min");
  });
  it("mostra horas e minutos", () => {
    expect(formatarDuracao("2026-11-21T10:00:00", "2026-11-21T11:05:00")).toBe("1h 05min");
  });
});
