/** Agrupa as séries de um treino por exercício, mantendo a ordem em que aparecem. */
export function agruparSeries(series) {
  const grupos = [];
  for (const serie of series) {
    let grupo = grupos.find((g) => g.exercicioId === serie.exercicioId);
    if (!grupo) {
      grupo = { exercicioId: serie.exercicioId, nome: serie.exercicioNome, series: [] };
      grupos.push(grupo);
    }
    grupo.series.push(serie);
  }
  return grupos;
}

export function contarConcluidas(series) {
  return series.filter((s) => s.concluida).length;
}

/** Formata uma data ISO (sem fuso) como "21/11/2026 14:30". */
export function formatarData(iso) {
  if (!iso) return "";
  const [data, hora = ""] = iso.split("T");
  const [ano, mes, dia] = data.split("-");
  return `${dia}/${mes}/${ano}${hora ? " " + hora.slice(0, 5) : ""}`;
}

/** Duração entre dois instantes ISO, como "45 min" ou "1h 05min". */
export function formatarDuracao(inicio, fim) {
  if (!inicio || !fim) return "";
  const minutos = Math.max(0, Math.round((new Date(fim) - new Date(inicio)) / 60000));
  if (minutos < 60) return `${minutos} min`;
  return `${Math.floor(minutos / 60)}h ${String(minutos % 60).padStart(2, "0")}min`;
}
