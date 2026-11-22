import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api, { mensagemDeErro } from "../services/api.js";
import { agruparSeries, contarConcluidas } from "../utils/treino.js";

const campo = "w-20 rounded border border-slate-300 px-2 py-1 text-center";

export default function Treino() {
  const navegar = useNavigate();
  const [treino, setTreino] = useState(null);
  const [rotinas, setRotinas] = useState([]);
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const { data, status } = await api.get("/treinos/em-andamento");
        if (status === 200 && data) setTreino(data);
        else setRotinas((await api.get("/rotinas")).data);
      } catch (e) {
        setErro(mensagemDeErro(e));
      } finally {
        setCarregando(false);
      }
    })();
  }, []);

  async function iniciar(rotinaId) {
    setErro("");
    try {
      setTreino((await api.post("/treinos", { rotinaId })).data);
    } catch (e) {
      setErro(mensagemDeErro(e));
    }
  }

  function alterarLocal(id, mudancas) {
    setTreino({ ...treino, series: treino.series.map((s) => (s.id === id ? { ...s, ...mudancas } : s)) });
  }

  // Envia a série para a API (chamado ao concluir a série ou ao sair do campo).
  async function salvarSerie(serie) {
    try {
      await api.put(`/treinos/series/${serie.id}`, {
        repeticoes: Number(serie.repeticoes),
        carga: Number(serie.carga) || 0,
        concluida: serie.concluida,
      });
      setErro("");
    } catch (e) {
      setErro(mensagemDeErro(e));
    }
  }

  async function alternarConclusao(serie) {
    const nova = { ...serie, concluida: !serie.concluida };
    alterarLocal(serie.id, { concluida: nova.concluida });
    await salvarSerie(nova);
  }

  async function finalizar() {
    try {
      await api.post(`/treinos/${treino.id}/finalizar`);
      navegar("/historico");
    } catch (e) {
      setErro(mensagemDeErro(e));
    }
  }

  if (carregando) return <p className="text-slate-600">Carregando...</p>;

  if (!treino) {
    return (
      <section className="space-y-3">
        <h1 className="text-2xl font-bold text-brand">Iniciar treino</h1>
        {erro && <p role="alert" className="rounded bg-red-50 p-2 text-sm text-red-700">{erro}</p>}
        {rotinas.length === 0 ? (
          <p className="text-slate-600">Crie uma rotina primeiro na aba Rotinas.</p>
        ) : (
          rotinas.map((r) => (
            <button key={r.id} type="button" onClick={() => iniciar(r.id)}
              className="block w-full rounded-lg border border-slate-200 bg-white p-4 text-left">
              <span className="font-bold">{r.nome}</span>
              <span className="block text-sm text-slate-600">{r.itens.length} exercício(s)</span>
            </button>
          ))
        )}
      </section>
    );
  }

  const total = treino.series.length;
  return (
    <section className="space-y-4">
      <header>
        <h1 className="text-2xl font-bold text-brand">{treino.rotinaNome}</h1>
        <p className="text-sm text-slate-600">{contarConcluidas(treino.series)} de {total} séries concluídas</p>
      </header>

      {agruparSeries(treino.series).map((grupo) => (
        <div key={grupo.exercicioId} className="rounded-lg border border-slate-200 bg-white p-3">
          <h2 className="mb-2 font-bold">{grupo.nome}</h2>
          {grupo.series.map((s) => (
            <div key={s.id} className="mb-2 flex items-center gap-2 text-sm">
              <span className="w-12">Série {s.numero}</span>
              <input aria-label={`Repetições da série ${s.numero} de ${grupo.nome}`} type="number" min="1"
                className={campo} value={s.repeticoes}
                onChange={(e) => alterarLocal(s.id, { repeticoes: e.target.value })}
                onBlur={() => salvarSerie(s)} />
              <span>rep</span>
              <input aria-label={`Carga da série ${s.numero} de ${grupo.nome}`} type="number" min="0" step="0.5"
                className={campo} value={s.carga}
                onChange={(e) => alterarLocal(s.id, { carga: e.target.value })}
                onBlur={() => salvarSerie(s)} />
              <span>kg</span>
              <input aria-label={`Concluir série ${s.numero} de ${grupo.nome}`} type="checkbox"
                className="h-6 w-6" checked={s.concluida} onChange={() => alternarConclusao(s)} />
            </div>
          ))}
        </div>
      ))}

      {erro && <p role="alert" className="rounded bg-red-50 p-2 text-sm text-red-700">{erro}</p>}
      <button type="button" onClick={finalizar} className="w-full rounded-lg bg-brand py-3 font-bold text-white">
        Finalizar treino
      </button>
    </section>
  );
}
