import { useEffect, useState } from "react";
import api, { mensagemDeErro } from "../services/api.js";
import { agruparSeries, formatarData, formatarDuracao } from "../utils/treino.js";

export default function Historico() {
  const [treinos, setTreinos] = useState([]);
  const [aberto, setAberto] = useState(null); // { id, detalhe }
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    api.get("/treinos")
      .then((r) => setTreinos(r.data))
      .catch((e) => setErro(mensagemDeErro(e)))
      .finally(() => setCarregando(false));
  }, []);

  async function alternar(id) {
    if (aberto?.id === id) return setAberto(null);
    try {
      setAberto({ id, detalhe: (await api.get(`/treinos/${id}`)).data });
    } catch (e) {
      setErro(mensagemDeErro(e));
    }
  }

  if (carregando) return <p className="text-slate-600">Carregando...</p>;

  return (
    <section className="space-y-3">
      <h1 className="text-2xl font-bold text-brand">Histórico</h1>
      {erro && <p role="alert" className="rounded bg-red-50 p-2 text-sm text-red-700">{erro}</p>}
      {treinos.length === 0 && !erro && (
        <p className="text-slate-600">Nenhum treino finalizado ainda. Que tal fazer o primeiro hoje?</p>
      )}
      {treinos.map((t) => (
        <article key={t.id} className="rounded-lg border border-slate-200 bg-white p-3">
          <button type="button" className="w-full text-left" onClick={() => alternar(t.id)}>
            <span className="font-bold">{t.rotinaNome}</span>
            <span className="block text-sm text-slate-600">
              {formatarData(t.finalizadoEm)} - {formatarDuracao(t.iniciadoEm, t.finalizadoEm)} -
              {" "}{t.seriesConcluidas}/{t.totalSeries} séries
            </span>
          </button>
          {aberto?.id === t.id && (
            <div className="mt-3 space-y-2 border-t border-slate-100 pt-2 text-sm">
              {agruparSeries(aberto.detalhe.series).map((g) => (
                <div key={g.exercicioId}>
                  <p className="font-semibold">{g.nome}</p>
                  <ul className="text-slate-600">
                    {g.series.map((s) => (
                      <li key={s.id}>
                        Série {s.numero}: {s.repeticoes} x {s.carga} kg {s.concluida ? "(feita)" : "(não feita)"}
                      </li>
                    ))}
                  </ul>
                </div>
              ))}
            </div>
          )}
        </article>
      ))}
    </section>
  );
}
