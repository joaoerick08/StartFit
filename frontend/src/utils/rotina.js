/** Linha vazia do formulário de rotina. */
export function novoItem(exercicioId = "") {
  return { exercicioId, series: 3, repeticoes: 10, cargaPlanejada: 0 };
}

/** Valida o formulário de rotina. Devolve uma mensagem de erro ou null se estiver válido. */
export function validarRotina({ nome, itens }) {
  if (!nome?.trim()) return "Dê um nome para a rotina.";
  if (!itens?.length) return "Adicione ao menos um exercício.";
  for (const item of itens) {
    if (!item.exercicioId) return "Escolha o exercício de cada linha.";
    if (!(Number(item.series) >= 1)) return "As séries devem ser no mínimo 1.";
    if (!(Number(item.repeticoes) >= 1)) return "As repetições devem ser no mínimo 1.";
    if (!(Number(item.cargaPlanejada) >= 0)) return "A carga não pode ser negativa.";
  }
  return null;
}

/** Converte o formulário no corpo esperado pela API. */
export function paraRequisicao({ nome, itens }) {
  return {
    nome: nome.trim(),
    itens: itens.map((i) => ({
      exercicioId: Number(i.exercicioId),
      series: Number(i.series),
      repeticoes: Number(i.repeticoes),
      cargaPlanejada: Number(i.cargaPlanejada) || 0,
    })),
  };
}
